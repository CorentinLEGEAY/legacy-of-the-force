param([ValidatePattern('^[a-z0-9_-]{1,8}$')][string]$Run,[string]$PythonPath='',[switch]$Resume)
$ErrorActionPreference='Stop'
if(-not $Run){throw 'Choose a fresh grouped fleet run.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$campaignPath=Join-Path $repoPath ".tools/fleet-$Run"
if((Test-Path -LiteralPath $campaignPath) -and -not $Resume){throw 'Preserve prior fleet evidence; choose a fresh run.'}
if($Resume -and -not(Test-Path -LiteralPath (Join-Path $campaignPath 'orchestrator-stop.json'))){throw 'Resume requires the recorded stop of the previous wrapper, with its native cases preserved.'}
function Final-PortOpen {return @([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()|Where-Object Port -eq 25589).Count -gt 0}
if(Final-PortOpen){throw 'A native final server is already live; inspect it first.'}
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not(Test-Path -LiteralPath $PythonPath)){throw 'Existing Python validation runtime required.'}
if(-not $Resume){New-Item -ItemType Directory -Path $campaignPath | Out-Null}
$shellPath=(Get-Process -Id $PID).Path
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
$candidateHash=(Get-FileHash -LiteralPath (Get-LotfArtifactPath -RepositoryRoot $repoPath) -Algorithm SHA256).Hash
function Completed-NativeCase([string]$Identity,[bool]$Recovery){
    $resultPath=Join-Path $repoPath ".tools/final-$Identity-result.json"
    if(-not(Test-Path -LiteralPath $resultPath)){return $false}
    $nativeResult=Get-Content -LiteralPath $resultPath -Raw|ConvertFrom-Json
    $proof=if($Recovery){'final-vehicle-recovery.nbt'}else{'final-vehicle-server.nbt'}
    if($nativeResult.run -ne $Identity -or -not $nativeResult.observed -or $nativeResult.failure -or $nativeResult.serverExitCode -ne 0 -or $nativeResult.serverStillLive -or $nativeResult.jarSha256 -ne $candidateHash -or $nativeResult.clients.Count -ne 2 -or @($nativeResult.clients|Where-Object{$_.exitCode -ne 0 -or $_.forced}).Count -gt 0 -or -not(Test-Path -LiteralPath (Join-Path $repoPath "run-final-$Identity/world/validation/$proof"))){throw "Preserve incomplete or incompatible native run $Identity; do not overwrite it."}
    return $true
}
function Invoke-NativeCase([string[]]$CaseArguments,[string]$LogPath){
    $info=[Diagnostics.ProcessStartInfo]::new();$info.FileName=$shellPath;$info.WorkingDirectory=$repoPath
    $info.UseShellExecute=$false;$info.CreateNoWindow=$true;$info.RedirectStandardOutput=$true;$info.RedirectStandardError=$true
    foreach($arg in @('-NonInteractive','-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'))+$CaseArguments){$info.ArgumentList.Add($arg)}
    $nativeRunner=[Diagnostics.Process]::Start($info);$nativeOutput=$nativeRunner.StandardOutput.ReadToEndAsync();$nativeError=$nativeRunner.StandardError.ReadToEndAsync()
    $nativeRunner.WaitForExit();$nativeExit=$nativeRunner.ExitCode
    [IO.File]::WriteAllText($LogPath,$nativeOutput.GetAwaiter().GetResult()+$nativeError.GetAwaiter().GetResult());$nativeRunner.Dispose();return $nativeExit
}
$results=[Collections.Generic.List[object]]::new()
foreach($design in @('duo','cargo')){
    $suffix=if($design -eq 'duo'){'d'}else{'c'};$fresh=$Run+$suffix;$recovery=$fresh+'r'
    Write-Output "STARTING: $design with two native riders; $fresh"
    if($Resume -and (Completed-NativeCase $fresh $false)){$freshExit=0;Write-Output "REUSED: stopped native run $fresh, matching candidate and clean process metadata"}
    else{$freshExit=Invoke-NativeCase -CaseArguments @('-Run',$fresh,'-VehicleProfile','-VehicleDesign',$design,'-PythonPath',$PythonPath) -LogPath (Join-Path $campaignPath "$design-session.log")}
    $recoveryExit=$null;$oracleExit=$null
    if(Final-PortOpen){throw 'Native final server still live; preserve it before any restart.'}
    if($freshExit -eq 0){
        Write-Output "RECOVERING: $design in a separate native JVM; $recovery"
        if($Resume -and (Completed-NativeCase $recovery $true)){$recoveryExit=0;Write-Output "REUSED: stopped native recovery $recovery"}
        else{$recoveryExit=Invoke-NativeCase -CaseArguments @('-Run',$recovery,'-VehicleRecoverFromRun',$fresh,'-PythonPath',$PythonPath) -LogPath (Join-Path $campaignPath "$design-recovery.log")}
        if(Final-PortOpen){throw 'Native recovery server still live; preserve it before continuing.'}
        if($recoveryExit -eq 0){
            & $PythonPath (Join-Path $PSScriptRoot 'check-fleet-driving.py') $fresh $recovery 1> (Join-Path $campaignPath "$design-oracle.json") 2> (Join-Path $campaignPath "$design-oracle-error.log")
            $oracleExit=$LASTEXITCODE
        }
    }
    $results.Add(@{design=$design;run=$fresh;recovery=$recovery;scenarioExit=$freshExit;recoveryExit=$recoveryExit;oracleExit=$oracleExit;passed=($freshExit -eq 0 -and $recoveryExit -eq 0 -and $oracleExit -eq 0)})
    @{run=$Run;scope='real two-socket fleet driving and restart; free initial vehicle fixture, no paid crafting claim';cases=$results.ToArray();complete=($results.Count -eq 2 -and @($results|Where-Object{-not $_.passed}).Count -eq 0)} |
        ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $campaignPath 'result.json') -Encoding utf8NoBOM
    Write-Output "COLLECTED: $design fresh=$freshExit recovery=$recoveryExit oracle=$oracleExit"
}
if(@($results|Where-Object{-not $_.passed}).Count -gt 0){throw 'Fleet campaign has failures; retain both independent cases before grouped corrections.'}
Write-Output 'OBSERVED: two production fleet models, native pilot/passenger inputs and exact separate-JVM reload verified.'
