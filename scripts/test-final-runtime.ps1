param([ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run,[string]$PythonPath,
      [ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$RecoverFromRun,[switch]$PlanetVoyages,[switch]$AssetGallery,[switch]$LoadProfile,
      [switch]$GroupCut,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$GroupRecoverFromRun,
      [ValidateSet('assemble','exchange','awaken')][string]$WorkshopCut,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$WorkshopRecoverFromRun,
      [switch]$VehicleProfile,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$VehicleRecoverFromRun,
      [ValidateSet('base','duo','cargo')][string]$VehicleDesign='base',
      [switch]$SystemsProfile,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$SystemsRecoverFromRun)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
if(-not $Run){throw 'Choose a fresh run identifier.'}
$groupScope=$GroupCut -or [bool]$GroupRecoverFromRun
$workshopScope=[bool]$WorkshopCut -or [bool]$WorkshopRecoverFromRun
$vehicleScope=$VehicleProfile -or [bool]$VehicleRecoverFromRun
if($VehicleDesign -ne 'base' -and -not $VehicleProfile){throw 'A fleet design requires a fresh VehicleProfile; recovery reads its original design.'}
$systemsScope=$SystemsProfile -or [bool]$SystemsRecoverFromRun
if($systemsScope -and ($GroupCut -or $GroupRecoverFromRun -or $RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or $workshopScope -or $vehicleScope -or ($SystemsProfile -and $SystemsRecoverFromRun))){throw 'Advanced systems validation requires its own exclusive scope.'}
if($vehicleScope -and ($GroupCut -or $GroupRecoverFromRun -or $RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or $workshopScope -or ($VehicleProfile -and $VehicleRecoverFromRun))){throw 'Vehicle validation requires its own exclusive scope.'}
if($workshopScope -and ($GroupCut -or $GroupRecoverFromRun -or $RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or ($WorkshopCut -and $WorkshopRecoverFromRun))){throw 'Workshop cut/recovery requires its own exclusive scope.'}
if($groupScope -and ($RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or ($GroupCut -and $GroupRecoverFromRun))){throw 'Group cut/recovery requires its own exclusive scope.'}
if($LoadProfile -and ($RecoverFromRun -or $PlanetVoyages -or $AssetGallery)){throw 'Load profiling requires its own fresh world and scope.'}
if($RecoverFromRun -and $PlanetVoyages){throw 'Read-only recovery and supplied travel are separate scopes.'}
if($AssetGallery -and ($RecoverFromRun -or $PlanetVoyages)){throw 'Native asset review requires its own fresh world and scope.'}
if(Get-NetTCPConnection -State Listen -LocalPort 25589 -ErrorAction SilentlyContinue){throw 'Port25589 is already occupied; preserve the existing server.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$prefix=Join-Path $repoPath ".tools/final-$Run"
$world=Join-Path $repoPath "run-final-$Run/world"
if(Get-ChildItem -LiteralPath (Join-Path $repoPath '.tools') -Filter "final-$Run-*" -File -ErrorAction SilentlyContinue){throw 'Use a new run ID; previous final logs/preflight files are preserved.'}
foreach($path in @((Split-Path -Parent $world),"$prefix-result.json",(Join-Path $repoPath "run-final-client-one-$Run"),(Join-Path $repoPath "run-final-client-two-$Run"))){if(Test-Path -LiteralPath $path){throw "Preserve existing run: $path"}}
if((git -C $repoPath status --porcelain --untracked-files=no)){throw 'Commit tracked changes before the grouped campaign.'}
$source=(git -C $repoPath rev-parse HEAD).Trim()
if($LASTEXITCODE -ne 0 -or $source -notmatch '^[0-9a-f]{40}$'){throw 'Cannot identify candidate source.'}
& (Join-Path $PSScriptRoot 'test-travel-network.ps1') -Run $Run -PrepareOnly
if(-not $? -or $LASTEXITCODE -ne 0){throw 'Native launch preparation failed.'}
$launch=Get-Content -LiteralPath (Join-Path $repoPath '.tools/travel-network-launch.json') -Raw | ConvertFrom-Json
$template=(Get-Content -LiteralPath (Join-Path $repoPath 'build/moddev/clientTwoRunProgramArgs.txt') -Raw).Replace('127.0.0.1:25587','127.0.0.1:25589')
if($template -notmatch '127\.0\.0\.1:25589'){throw 'Pinned native connect target is missing.'}
$jar=Get-LotfArtifactPath -RepositoryRoot $repoPath
if(-not (Test-Path -LiteralPath $jar)){throw 'Build the consolidated candidate before running its native campaign.'}
$jarHash=(Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not (Test-Path -LiteralPath $PythonPath)){throw 'An existing Python/Pillow runtime is required for the packaged byte preflight.'}
& $PythonPath (Join-Path $PSScriptRoot 'check-final-runtime.py') --artifact-only > "$prefix-artifact-preflight.json"
if($LASTEXITCODE -ne 0){throw 'Build the current JAR: its main bytes differ from the prepared native run. No server/client launched.'}
$serverInfo=[Diagnostics.ProcessStartInfo]::new();$serverInfo.FileName=(Get-Process -Id $PID).Path
foreach($arg in @('-NoProfile','-File',(Join-Path $PSScriptRoot 'run-final-runtime-server.ps1'),'-Run',$Run,'-Source',$source)){$serverInfo.ArgumentList.Add($arg)}
if($RecoverFromRun){$serverInfo.ArgumentList.Add('-RecoverFromRun');$serverInfo.ArgumentList.Add($RecoverFromRun)}
if($PlanetVoyages){$serverInfo.ArgumentList.Add('-PlanetVoyages')}
if($AssetGallery){$serverInfo.ArgumentList.Add('-AssetGallery')}
if($LoadProfile){$serverInfo.ArgumentList.Add('-LoadProfile')}
if($GroupCut){$serverInfo.ArgumentList.Add('-GroupCut')}
if($GroupRecoverFromRun){$serverInfo.ArgumentList.Add('-GroupRecoverFromRun');$serverInfo.ArgumentList.Add($GroupRecoverFromRun)}
if($WorkshopCut){$serverInfo.ArgumentList.Add('-WorkshopCut');$serverInfo.ArgumentList.Add($WorkshopCut)}
if($WorkshopRecoverFromRun){$serverInfo.ArgumentList.Add('-WorkshopRecoverFromRun');$serverInfo.ArgumentList.Add($WorkshopRecoverFromRun)}
if($VehicleProfile){$serverInfo.ArgumentList.Add('-VehicleProfile')}
if($VehicleDesign -ne 'base'){$serverInfo.ArgumentList.Add('-VehicleDesign');$serverInfo.ArgumentList.Add($VehicleDesign)}
if($VehicleRecoverFromRun){$serverInfo.ArgumentList.Add('-VehicleRecoverFromRun');$serverInfo.ArgumentList.Add($VehicleRecoverFromRun)}
if($SystemsProfile){$serverInfo.ArgumentList.Add('-SystemsProfile')}
if($SystemsRecoverFromRun){$serverInfo.ArgumentList.Add('-SystemsRecoverFromRun');$serverInfo.ArgumentList.Add($SystemsRecoverFromRun)}
$cutRequired=$GroupCut -or [bool]$WorkshopCut
$cutPrefix=if($WorkshopCut){'final-workshop'}else{'final-group'}
$cutPattern=if($WorkshopCut){'FINAL_WORKSHOP_CUT_READY pid=([0-9]+)'}else{'FINAL_GROUP_CUT_READY pid=([0-9]+)'}
$serverMarker=if($systemsScope){'FINAL_SYSTEMS_SERVER'}elseif($vehicleScope){'FINAL_VEHICLE_SERVER'}elseif($workshopScope){'FINAL_WORKSHOP_SERVER'}elseif($groupScope){'FINAL_GROUP_SERVER'}elseif($RecoverFromRun){'FINAL_RECOVERY_SERVER'}elseif($PlanetVoyages){'FINAL_VOYAGES_SERVER'}elseif($AssetGallery){'FINAL_ASSETS_SERVER'}elseif($LoadProfile){'FINAL_LOAD_SERVER'}else{'FINAL_NATIVE_SERVER'}
$serverInfo.WorkingDirectory=$repoPath;$serverInfo.UseShellExecute=$false;$serverInfo.CreateNoWindow=$true
$serverInfo.RedirectStandardInput=$true;$serverInfo.RedirectStandardOutput=$true;$serverInfo.RedirectStandardError=$true
$runner=[Diagnostics.Process]::new();$runner.StartInfo=$serverInfo
$started=Get-Date;$runner.Start() | Out-Null
$serverOut=$runner.StandardOutput.ReadToEndAsync();$serverErr=$runner.StandardError.ReadToEndAsync()
$log=Join-Path (Split-Path -Parent $world) 'logs/latest.log'
$clients=[Collections.Generic.List[object]]::new();$results=[Collections.Generic.List[object]]::new()
$observed=$false;$failureText=$null;$serverExit=$null;$serverStillLive=$false
$nativeKill=$null
function Server-Text {if((Test-Path -LiteralPath $log) -and (Get-Item -LiteralPath $log).LastWriteTime -ge $started){return Get-Content -LiteralPath $log -Raw};return ''}
try {
    $deadline=(Get-Date).AddSeconds(180)
    $ready=$false
    while(-not $runner.HasExited -and (Get-Date) -lt $deadline){
        $snapshot=[string](Server-Text)
        $listener=Get-NetTCPConnection -State Listen -LocalPort 25589 -ErrorAction SilentlyContinue | Where-Object {$_.LocalAddress -eq '127.0.0.1'}
        if($snapshot -match 'Done \([0-9.,]+s\)!' -and $listener){$ready=$true;break}
        Start-Sleep -Milliseconds 250
    }
    if(-not $ready -or $runner.HasExited){throw 'Final native server did not start.'}
    foreach($index in 1,2){
        $suffix=if($index -eq 1){'one'}else{'two'};$name=if($index -eq 1){'FinalOne'}else{'FinalTwo'}
        $profile=Join-Path $repoPath "run-final-client-$suffix-$Run";New-Item -ItemType Directory -Path $profile | Out-Null
        $language=if($index -eq 1){'fr_fr'}else{'en_us'};$height=if($AssetGallery -or $LoadProfile -or $groupScope -or $workshopScope -or $vehicleScope -or $systemsScope){720}elseif($index -eq 1){360}else{480};$width=if($AssetGallery -or $LoadProfile -or $groupScope -or $workshopScope -or $vehicleScope -or $systemsScope){1280}else{640}
        @"
version:3955
onboardAccessibility:false
renderDistance:3
simulationDistance:5
maxFps:30
pauseOnLostFocus:false
fullscreen:false
enableVsync:false
lang:$language
guiScale:2
tutorialStep:none
"@ | Set-Content -LiteralPath (Join-Path $profile 'options.txt') -Encoding ascii
        $program="$prefix-client$index-args.txt"
        ($template.Replace('ForceTesterTwo',$name)+"`n--width`n$width`n--height`n$height`n") | Set-Content -LiteralPath $program -Encoding utf8NoBOM
        $arguments=[Collections.Generic.List[string]]::new();foreach($arg in $launch.arguments){$arguments.Add([string]$arg)}
        $main=$arguments.IndexOf('net.neoforged.devlaunch.Main');if($main -lt 0){throw 'Unexpected native launch entry point.'}
        foreach($arg in @('-Xms256M','-Xmx1536M','-Dlotf.validation.finalCampaign=true','-Dlotf.dev.display=3')){$arguments.Insert($main,$arg)}
        if($AssetGallery){$arguments.Insert($main,'-Dlotf.validation.finalAssets=true')}
        if($LoadProfile){$arguments.Insert($main,'-Dlotf.validation.finalLoad=true')}
        if($groupScope){$arguments.Insert($main,'-Dlotf.validation.finalGroups=true')}
        if($workshopScope){$arguments.Insert($main,'-Dlotf.validation.finalWorkshop=true')}
        if($vehicleScope){$arguments.Insert($main,'-Dlotf.validation.finalVehicle=true')}
        if($systemsScope){$arguments.Insert($main,'-Dlotf.validation.finalSystems=true')}
        if($index -eq 1 -and -not $AssetGallery -and -not $LoadProfile -and -not $groupScope -and -not $workshopScope -and -not $vehicleScope -and -not $systemsScope){$arguments.Insert($main,'-Dlotf.validation.smallGui=true')}
        $arguments[$arguments.Count-1]='@'+$program.Replace('\','\\')
        $clientInfo=[Diagnostics.ProcessStartInfo]::new();$clientInfo.FileName=Join-Path $repoPath ".tools/java-client-$suffix/bin/java.exe"
        if(-not (Test-Path -LiteralPath $clientInfo.FileName)){throw 'Existing isolated Java21 client runtime required.'}
        foreach($arg in $arguments){$clientInfo.ArgumentList.Add($arg)}
        $clientInfo.WorkingDirectory=$profile;$clientInfo.UseShellExecute=$false;$clientInfo.CreateNoWindow=$true
        $clientInfo.RedirectStandardOutput=$true;$clientInfo.RedirectStandardError=$true
        foreach($entry in $launch.environment.PSObject.Properties){$clientInfo.Environment[$entry.Name]=[string]$entry.Value}
        $client=[Diagnostics.Process]::new();$client.StartInfo=$clientInfo;$client.Start() | Out-Null
        $clients.Add(@{Process=$client;Out=$client.StandardOutput.ReadToEndAsync();Err=$client.StandardError.ReadToEndAsync();Profile=$profile;Name=$name})
        Write-Output "STARTED: $name PID=$($client.Id), display3, $language, ${width}x$height"
    }
    $deadline=(Get-Date).AddSeconds(660)
    while((Get-Date) -lt $deadline){
        $text=Server-Text
        if($text -match ($serverMarker+'_FAILED')){throw 'Final server recorded a failed or incomplete case; preserve its proof.'}
        if($cutRequired -and -not $nativeKill -and $text -match $cutPattern){
            $ownedServerId=[int]$Matches[1]
            $checkpoint=Join-Path $world "validation/$cutPrefix-cut.nbt"
            $pidFile=Join-Path $world "validation/$cutPrefix-cut-pid.txt"
            if(-not (Test-Path -LiteralPath $checkpoint) -or [int](Get-Content -LiteralPath $pidFile -Raw) -ne $ownedServerId){throw 'Owned native checkpoint/PID mismatch.'}
            $native=Get-Process -Id $ownedServerId
            try {
                $null=$native.Handle
                $metadata=Get-CimInstance Win32_Process -Filter "ProcessId = $ownedServerId"
                $listener=Get-NetTCPConnection -State Listen -LocalPort 25589 -ErrorAction Stop | Where-Object {$_.LocalAddress -eq '127.0.0.1' -and $_.OwningProcess -eq $ownedServerId}
                $nativePath=[IO.Path]::GetFullPath($native.Path)
                $jdkRoot=[IO.Path]::GetFullPath((Join-Path $repoPath '.tools/java'))+[IO.Path]::DirectorySeparatorChar
                if($metadata.Name -ne 'java.exe' -or -not $nativePath.StartsWith($jdkRoot,[StringComparison]::OrdinalIgnoreCase) -or $metadata.CommandLine -notmatch 'serverRunProgramArgs.txt' -or $native.StartTime -lt $started.AddSeconds(-1) -or -not $listener){throw 'PID/start/path/command/loopback listener do not identify this owned native server.'}
                $nativeStarted=$native.StartTime.ToUniversalTime().ToString('O');$issued=[DateTime]::UtcNow.ToString('O')
                Stop-Process -Id $ownedServerId
                if(-not $native.WaitForExit(5000)){throw 'Owned native server survived forced termination.'}
                if($native.ExitCode -eq 0){throw 'A normal exit does not prove a process interruption.'}
                $nativeKill=@{run=$Run;pid=$ownedServerId;nativeExitCode=$native.ExitCode;nativeStartedUtc=$nativeStarted;issuedUtc=$issued;exitedUtc=[DateTime]::UtcNow.ToString('O');executable=$nativePath;checkpointSha256=(Get-FileHash -LiteralPath $checkpoint -Algorithm SHA256).Hash;listenerPort=25589;world=$world}
                $nativeKill | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath "$prefix-native-kill.json"
                Write-Output "KILLED: owned native server PID=$ownedServerId, abnormal exit recorded."
            } finally {$native.Dispose()}
        }
        if($runner.HasExited -and (-not $cutRequired -or -not $nativeKill)){throw 'Native server runner ended before the required final observation.'}
        $finished=0
        foreach($item in $clients){
            $clientLog=Join-Path $item.Profile 'logs/latest.log'
            if((Test-Path -LiteralPath $clientLog) -and (Get-Content -LiteralPath $clientLog -Raw) -match 'FINAL_NATIVE_CLIENT_FAILED'){throw "Native client failed: $($item.Name)"}
            if($item.Process.HasExited){
                if($item.Process.ExitCode -ne 0 -or -not (Test-Path -LiteralPath (Join-Path $item.Profile 'validation/final-runtime-client.nbt'))){throw "Native client exited without completion: $($item.Name)"}
                $finished++
            }
        }
        if($finished -eq 2 -and (($cutRequired -and $nativeKill) -or $text -match ($serverMarker+'_PASS'))){$observed=$true;break}
        Start-Sleep -Milliseconds 250
    }
    if(-not $observed){throw 'Final grouped scenario did not finish within its bound.'}
}catch{$failureText=$_.ToString()}
finally {
    if(-not $runner.HasExited -and -not $nativeKill){$runner.StandardInput.WriteLine('stop');$runner.StandardInput.Flush()}
    if($runner.WaitForExit(30000)){
        $serverExit=$runner.ExitCode
        ($serverOut.GetAwaiter().GetResult()+$serverErr.GetAwaiter().GetResult()) | Set-Content -LiteralPath "$prefix-server.log"
        $runner.Dispose()
    }else{$serverStillLive=$true;"Owned server runner remains live: PID=$($runner.Id). Inspect native port25589 and preserve this process; no forced success." | Set-Content -LiteralPath "$prefix-server-pending.txt"}
    foreach($item in $clients){
        $forced=$false;if(-not $item.Process.WaitForExit(15000)){$forced=$true;$item.Process.Kill();$item.Process.WaitForExit(5000) | Out-Null}
        if($item.Process.HasExited){
            ($item.Out.GetAwaiter().GetResult()+$item.Err.GetAwaiter().GetResult()) | Set-Content -LiteralPath "$prefix-$($item.Name)-console.log"
            $results.Add(@{name=$item.Name;pid=$item.Process.Id;exitCode=$item.Process.ExitCode;forced=$forced;profile=$item.Profile});$item.Process.Dispose()
        }else{$results.Add(@{name=$item.Name;pid=$item.Process.Id;exitCode=$null;forced=$true;profile=$item.Profile})}
    }
    @{run=$Run;source=$source;systemsProfile=[bool]$SystemsProfile;systemsRecoveryFromRun=$SystemsRecoverFromRun;vehicleProfile=[bool]$VehicleProfile;vehicleRecoveryFromRun=$VehicleRecoverFromRun;recoveryFromRun=$RecoverFromRun;planetVoyages=[bool]$PlanetVoyages;assetGallery=[bool]$AssetGallery;loadProfile=[bool]$LoadProfile;workshopCut=$WorkshopCut;workshopRecoveryFromRun=$WorkshopRecoverFromRun;groupCut=[bool]$GroupCut;groupRecoveryFromRun=$GroupRecoverFromRun;nativeKill=$nativeKill;startedUtc=$started.ToUniversalTime().ToString('O');jarSha256=$jarHash;observed=$observed;failure=$failureText;serverExitCode=$serverExit;serverStillLive=$serverStillLive;clients=$results.ToArray();finishedUtc=[DateTime]::UtcNow.ToString('O')} | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath "$prefix-result.json"
}
if($failureText){throw $failureText}
if($cutRequired){
    if(-not $observed -or $serverStillLive -or -not $nativeKill -or $serverExit -eq 0 -or @($results|Where-Object {$_.exitCode -ne 0 -or $_.forced}).Count -ne 0){throw 'Expected native interruption and both socket disconnects are not verified.'}
    Write-Output 'OBSERVED: owned native process cut and two client exits. Recovery and check-final-groups.py are still required.'
    exit 0
}
if(-not $observed -or $serverStillLive -or $serverExit -ne 0 -or (Server-Text) -notmatch 'All dimensions are saved' -or @($results|Where-Object {$_.exitCode -ne 0 -or $_.forced}).Count -ne 0){throw 'Final native shutdown is not verified clean.'}
if($LoadProfile){Write-Output 'OBSERVED: native server/two-client load artifacts. Run check-final-load.py before any validation claim.'}
elseif($vehicleScope){Write-Output 'OBSERVED: native vehicle artifacts. Run check-final-vehicle.py (maintenance) or check-fleet-driving.py (Duo/Cargo) before any validation claim.'}
elseif($systemsScope){Write-Output 'OBSERVED: native advanced-system artifacts. Run check-final-systems.py before any validation claim.'}
else{Write-Output 'OBSERVED: native server/two-client artifacts. Run check-final-runtime.py before any validation claim.'}
