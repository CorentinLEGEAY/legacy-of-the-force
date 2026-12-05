param([ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run,[string[]]$Cases=@())
$ErrorActionPreference='Stop'
if(-not $Run){throw 'Choose a fresh grouped test run.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$runPath=Join-Path $repoPath "run-groups-$Run";$prefix=Join-Path $repoPath ".tools/groups-$Run"
if((Test-Path -LiteralPath $runPath) -or (Get-ChildItem -LiteralPath (Join-Path $repoPath '.tools') -Filter "groups-$Run-*" -File)){throw 'Preserve existing group worlds/evidence; choose another run ID.'}
if(Get-NetTCPConnection -State Listen -LocalPort 25590 -ErrorAction SilentlyContinue){throw 'Existing listener on25590 must be preserved.'}
if(git -C $repoPath status --porcelain --untracked-files=no){throw 'Commit tracked changes before native group cases.'}
$source=(git -C $repoPath rev-parse HEAD).Trim();if($LASTEXITCODE -ne 0 -or $source -notmatch '^[0-9a-f]{40}$'){throw 'Exact source commit required.'}
New-Item -ItemType Directory -Path $runPath | Out-Null
'eula=true' | Set-Content -LiteralPath (Join-Path $runPath 'eula.txt') -Encoding ascii
@'
server-ip=127.0.0.1
server-port=25590
online-mode=false
enable-rcon=false
spawn-protection=0
level-name=world
level-seed=20261205
level-type=minecraft:flat
generator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}
generate-structures=false
difficulty=peaceful
view-distance=3
simulation-distance=3
'@ | Set-Content -LiteralPath (Join-Path $runPath 'server.properties') -Encoding ascii
$init="$prefix-server.init.gradle"
@"
gradle.projectsEvaluated {
    rootProject.neoForge.runs.named('server') {
        gameDirectory = rootProject.file('run-groups-$Run')
        systemProperty 'neoforge.enableGameTest', 'true'
        systemProperty 'lotf.validation.source', '$source'
    }
}
"@ | Set-Content -LiteralPath $init -Encoding ascii
$allCases=@('grouptierbudgets','grouprotationdeposit','groupprotectedsweep','groupoccupieddeposit','groupenergyrefusal','grouppermissionrevocation','groupthrow','grouppreparedrecovery','groupheldrecovery','groupstagedrecovery','groupcommittedrecovery','grouplateedit','groupopaquerecovery','groupforeignsource')
[string[]]$selectedCases=if($Cases.Count){$Cases}else{$allCases}
if(@($selectedCases | Where-Object {$_ -notin $allCases}).Count -or @($selectedCases | Select-Object -Unique).Count -ne $selectedCases.Count){throw 'Only distinct registered group case names are allowed.'}
$info=[Diagnostics.ProcessStartInfo]::new();$info.FileName=(Get-Process -Id $PID).Path
foreach($arg in @('-NoProfile','-File',(Join-Path $PSScriptRoot 'gradle.ps1'),'runServer','--init-script',$init,'--console=plain')){$info.ArgumentList.Add($arg)}
$info.WorkingDirectory=$repoPath;$info.UseShellExecute=$false;$info.CreateNoWindow=$true;$info.RedirectStandardInput=$true;$info.RedirectStandardOutput=$true;$info.RedirectStandardError=$true
$runner=[Diagnostics.Process]::new();$runner.StartInfo=$info;$started=Get-Date;$runner.Start() | Out-Null
$out=$runner.StandardOutput.ReadToEndAsync();$err=$runner.StandardError.ReadToEndAsync();$log=Join-Path $runPath 'logs/latest.log';$completed=[Collections.Generic.List[string]]::new();$failed=[Collections.Generic.List[object]]::new();$failure=$null;$exit=$null;$live=$false
function Wait-GroupMarker([string]$Pattern,[int]$Seconds,[string]$CaseName){
    $deadline=(Get-Date).AddSeconds($Seconds)
    while(-not $runner.HasExited -and (Get-Date) -lt $deadline){
        if((Test-Path -LiteralPath $log) -and (Get-Item -LiteralPath $log).LastWriteTime -ge $started){
            $text=Get-Content -LiteralPath $log -Raw
            if($text -match 'Unknown or incomplete command|Can.t find the test function|No such test|Failed to start the minecraft server'){throw 'Native group command/startup failed; preserve its log and proof.'}
            if($CaseName -and $text -match ('GROUP_CASE_FAILED name='+$CaseName+'\b')){throw "Native group case failed: $CaseName"}
            if($text -match $Pattern){return}
        }
        Start-Sleep -Milliseconds 250
    }
    throw "Missing native group marker: $Pattern"
}
try{
    Wait-GroupMarker 'Done \([0-9.,]+s\)!' 180
    for($index=0;$index -lt $selectedCases.Count;$index++){
        $name=$selectedCases[$index];$x=200+$index*100
        try{
            $runner.StandardInput.WriteLine("execute in minecraft:overworld positioned $x 100 200 run test run $name");$runner.StandardInput.Flush()
            Wait-GroupMarker ("GROUP_CASE_PASS name="+$name+'\b') 100 $name
            if(-not (Test-Path -LiteralPath (Join-Path $runPath "world/validation/groups/$name.nbt"))){throw 'Native group evidence file missing.'}
            $completed.Add($name);Write-Output "OBSERVED: dedicated embedded-actor case $name"
        }catch{$failed.Add(@{name=$name;error=$_.ToString()});Write-Output "FAILED: $name; preserve evidence and continue independent cases.";if($runner.HasExited){throw}}
    }
    if($failed.Count){throw "Grouped collection contains $($failed.Count) failed cases; correct after reviewing the whole batch."}
}catch{$failure=$_.ToString()}
finally{
    if(-not $runner.HasExited){$runner.StandardInput.WriteLine('stop');$runner.StandardInput.Flush()}
    if($runner.WaitForExit(30000)){$exit=$runner.ExitCode;($out.GetAwaiter().GetResult()+$err.GetAwaiter().GetResult()) | Set-Content -LiteralPath "$prefix-server.log";$runner.Dispose()}
    else{$live=$true;"Owned group runner remains live: PID=$($runner.Id). Preserve this handle/world." | Set-Content -LiteralPath "$prefix-server-pending.txt"}
    @{run=$Run;source=$source;requested=$selectedCases;observed=($null -eq $failure -and $completed.Count -eq $selectedCases.Count -and -not $live -and $exit -eq 0);failure=$failure;completed=$completed.ToArray();failed=$failed.ToArray();serverExitCode=$exit;serverStillLive=$live;startedUtc=$started.ToUniversalTime().ToString('O');finishedUtc=[DateTime]::UtcNow.ToString('O')} | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath "$prefix-result.json"
}
if($failure){throw $failure}
if($live -or $exit -ne 0 -or (Get-Content -LiteralPath $log -Raw) -notmatch 'All dimensions are saved'){throw 'Native grouped test shutdown is not verified clean.'}
Write-Output 'OBSERVED: selected embedded-actor group cases; run check-block-groups.py before validation. No socket/process-crash claim.'
