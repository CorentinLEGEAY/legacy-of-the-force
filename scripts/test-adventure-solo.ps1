param([ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run,
      [ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$SourceRun='fg04o1',[string]$PythonPath)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
if(-not $Run){throw 'Fresh paid solo run required.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$prefix=Join-Path $repoPath ".tools/solo-adventure-$Run"
$profile=Join-Path $repoPath "run-adventure-solo-$Run"
$world=Join-Path $profile 'saves/AdventureSolo'
$sourceWorld=Join-Path $repoPath "run-adventure-$SourceRun/world"
if((Test-Path -LiteralPath $profile) -or (Get-ChildItem -LiteralPath (Join-Path $repoPath '.tools') -Filter "solo-adventure-$Run-*" -File)){throw 'Preserve existing solo profile/evidence; choose another run ID.'}
if(git -C $repoPath status --porcelain --untracked-files=no){throw 'Commit tracked changes before native solo.'}
$source=(git -C $repoPath rev-parse HEAD).Trim();if($LASTEXITCODE -ne 0 -or $source -notmatch '^[0-9a-f]{40}$'){throw 'Exact source commit required.'}
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not (Test-Path -LiteralPath $PythonPath)){throw 'Existing Python runtime required.'}
$identityCode=@'
import sys,struct,uuid,json
from pathlib import Path
sys.path.insert(0,str(Path(sys.argv[1])/'scripts'))
from read_nbt import load
root=Path(sys.argv[2])
proof=load(root/'validation/adventure-observation-server.nbt');assert proof['passed']
owner=proof['before'][0]['UUID'];peer=proof['before'][1]['UUID']
uid=lambda value:str(uuid.UUID(bytes=struct.pack('>4i',*value)))
assert 'Player' not in load(root/'level.dat')['Data'],'First boot must use the dedicated native player file, not rewrite embedded owner data'
vehicles=load(root/'validation/adventure-observation-recovery-server.nbt')['vehicles']
vehicle=next(v for v in vehicles if v['vehicleState']['ownerId']==owner)
assert load(root/f'playerdata/{uid(owner)}.dat')['UUID']==owner
print(json.dumps({'owner':uid(owner),'peer':uid(peer),'vehicle':uid(vehicle['UUID'])}))
'@
$identity=& $PythonPath -c $identityCode $repoPath $sourceWorld | ConvertFrom-Json
if($LASTEXITCODE -ne 0 -or -not $identity.owner){throw 'Verified stopped paid source and original owner required.'}
$lock=[IO.File]::Open((Join-Path $sourceWorld 'session.lock'),[IO.FileMode]::Open,[IO.FileAccess]::ReadWrite,[IO.FileShare]::None)
try{
    if((Get-Item -LiteralPath $sourceWorld).Attributes -band [IO.FileAttributes]::ReparsePoint -or (Get-ChildItem -LiteralPath $sourceWorld -Recurse -Attributes ReparsePoint)){throw 'Linked source entries refused.'}
    New-Item -ItemType Directory -Path $world | Out-Null
    New-Item -ItemType Directory -Path (Join-Path $profile 'validation') | Out-Null
    $files=@(Get-ChildItem -LiteralPath $sourceWorld -Recurse -File | Where-Object {$_.FullName -ne (Join-Path $sourceWorld 'session.lock')})
    $hashes=@($files | ForEach-Object {@{path=[IO.Path]::GetRelativePath($sourceWorld,$_.FullName);sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}})
    foreach($file in $files){$target=Join-Path $world ([IO.Path]::GetRelativePath($sourceWorld,$file.FullName));New-Item -ItemType Directory -Path (Split-Path -Parent $target) -Force | Out-Null;Copy-Item -LiteralPath $file.FullName -Destination $target}
    Copy-Item -LiteralPath (Join-Path $sourceWorld "playerdata/$($identity.owner).dat") -Destination (Join-Path $profile 'validation/solo-first-baseline-player.nbt')
    @{sourceRun=$SourceRun;files=$hashes} | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath "$prefix-source.json"
}finally{$lock.Dispose()}
@'
version:3955
onboardAccessibility:false
renderDistance:3
simulationDistance:5
maxFps:30
pauseOnLostFocus:false
fullscreen:false
enableVsync:false
lang:fr_fr
guiScale:2
tutorialStep:none
'@ | Set-Content -LiteralPath (Join-Path $profile 'options.txt') -Encoding ascii
& (Join-Path $PSScriptRoot 'test-travel-network.ps1') -Run $Run -PrepareOnly
if(-not $? -or $LASTEXITCODE -ne 0){throw 'Native solo launch preparation failed.'}
$launch=Get-Content -LiteralPath (Join-Path $repoPath '.tools/travel-network-launch.json') -Raw | ConvertFrom-Json
$template=Get-Content -LiteralPath (Join-Path $repoPath 'build/moddev/clientTwoRunProgramArgs.txt') -Raw
$marker=$template.IndexOf('# User Supplied Program Arguments');if($marker -lt 0){throw 'Pinned QuickPlay argument template changed.'}
$header=$template.Substring(0,$marker)
if($header -match '(?m)^--uuid\r?$'){throw 'Pinned common UUID arguments need explicit review; no duplicate identity flag allowed.'}
& $PythonPath (Join-Path $PSScriptRoot 'check-final-runtime.py') --artifact-only > "$prefix-artifact-preflight.json"
if($LASTEXITCODE -ne 0){throw 'Prepared main bytes must match candidate JAR.'}
$jarHash=(Get-FileHash -LiteralPath (Get-LotfArtifactPath -RepositoryRoot $repoPath) -Algorithm SHA256).Hash
$program="$prefix-args.txt"
($header+"# User Supplied Program Arguments`n--username`nAdventureOne`n--uuid`n$($identity.owner)`n--quickPlaySingleplayer`nAdventureSolo`n--width`n1280`n--height`n720`n") | Set-Content -LiteralPath $program -Encoding utf8NoBOM
$results=[Collections.Generic.List[object]]::new();$started=[DateTime]::UtcNow;$failure=$null
try{
    foreach($mode in @('First','Reload')){
        $lower=$mode.ToLowerInvariant()
        if($mode -eq 'Reload'){
            Copy-Item -LiteralPath (Join-Path $world "playerdata/$($identity.owner).dat") -Destination (Join-Path $profile 'validation/solo-reload-baseline-player.nbt')
            Copy-Item -LiteralPath (Join-Path $world 'level.dat') -Destination (Join-Path $profile 'validation/solo-first-final-level.nbt')
        }
        $arguments=[Collections.Generic.List[string]]::new();foreach($arg in $launch.arguments){$arguments.Add([string]$arg)}
        $main=$arguments.IndexOf('net.neoforged.devlaunch.Main');if($main -lt 0){throw 'Unexpected native entry point.'}
        foreach($arg in @('-Xms256M','-Xmx3072M','-Dlotf.dev.display=3','-Dlotf.validation.soloAdventure=true',"-Dlotf.validation.soloAdventure.mode=$mode","-Dlotf.validation.soloAdventure.owner=$($identity.owner)","-Dlotf.validation.soloAdventure.vehicle=$($identity.vehicle)","-Dlotf.validation.source=$source")){$arguments.Insert($main,$arg)}
        $arguments[$arguments.Count-1]='@'+$program.Replace('\','\\')
        $info=[Diagnostics.ProcessStartInfo]::new();$info.FileName=Join-Path $repoPath '.tools/java-client-one/bin/java.exe'
        foreach($arg in $arguments){$info.ArgumentList.Add($arg)}
        foreach($entry in $launch.environment.PSObject.Properties){$info.Environment[$entry.Name]=[string]$entry.Value}
        $info.WorkingDirectory=$profile;$info.UseShellExecute=$false;$info.CreateNoWindow=$true;$info.RedirectStandardOutput=$true;$info.RedirectStandardError=$true
        $client=[Diagnostics.Process]::new();$client.StartInfo=$info;$client.Start() | Out-Null
        $out=$client.StandardOutput.ReadToEndAsync();$err=$client.StandardError.ReadToEndAsync();$forced=$false;$passed=$false;$modeFailure=$null
        Write-Output "STARTED: integrated $mode PID=$($client.Id), owner=AdventureOne, display3,1280x720"
        try{
            $deadline=(Get-Date).AddSeconds(560)
            while(-not $client.HasExited -and (Get-Date) -lt $deadline){
                $log=Join-Path $profile 'logs/latest.log'
                if((Test-Path -LiteralPath $log) -and (Get-Content -LiteralPath $log -Raw) -match 'SOLO_ADVENTURE_(CLIENT|SERVER)_FAILED'){throw 'Native integrated action failed; preserve partial proofs.'}
                $client.WaitForExit(1000) | Out-Null
            }
            if(-not $client.HasExited){throw 'Owned integrated solo deadline exceeded.'}
            $passed=$client.ExitCode -eq 0 -and (Test-Path -LiteralPath (Join-Path $world "validation/solo-adventure-$lower-server.nbt")) -and (Test-Path -LiteralPath (Join-Path $profile "validation/solo-adventure-$lower-client.nbt"))
            if(-not $passed){throw 'Integrated JVM exited without both completion proofs.'}
        }catch{$modeFailure=$_.ToString()}
        finally{
            if(-not $client.WaitForExit(30000)){$forced=$true;$client.Kill();$client.WaitForExit(5000) | Out-Null}
            ($out.GetAwaiter().GetResult()+$err.GetAwaiter().GetResult()) | Set-Content -LiteralPath "$prefix-$lower-console.log"
            $nativeLog=Join-Path $profile 'logs/latest.log';if(Test-Path -LiteralPath $nativeLog){Copy-Item -LiteralPath $nativeLog -Destination "$prefix-$lower-native.log"}
            $results.Add(@{mode=$mode;pid=$client.Id;exitCode=$client.ExitCode;forced=$forced;observed=$passed;failure=$modeFailure});$client.Dispose()
        }
        if($modeFailure){throw $modeFailure}
        if($forced -or (Get-Content -LiteralPath "$prefix-$lower-native.log" -Raw) -notmatch 'All dimensions are saved'){throw 'Integrated shutdown is not verified clean.'}
    }
}catch{$failure=$_.ToString()}
finally{
    @{run=$Run;sourceWorld=$SourceRun;source=$source;jarSha256=$jarHash;owner=$identity.owner;peer=$identity.peer;vehicle=$identity.vehicle;startedUtc=$started.ToString('O');finishedUtc=[DateTime]::UtcNow.ToString('O');failure=$failure;observed=($null -eq $failure -and $results.Count -eq 2);jvms=$results.ToArray()} | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath "$prefix-result.json"
}
if($failure){throw $failure}
Write-Output 'OBSERVED: two native integrated JVMs. Run check-adventure-solo.py before validation.'
