param([ValidatePattern('^[a-z0-9_-]{1,8}$')][string]$Run,[string]$PythonPath='')
$ErrorActionPreference='Stop'
if(-not $Run){throw 'Choose a fresh grouped fleet run.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$campaignPath=Join-Path $repoPath ".tools/fleet-$Run"
if(Test-Path -LiteralPath $campaignPath){throw 'Preserve prior fleet evidence; choose a fresh run.'}
if(Get-NetTCPConnection -LocalPort 25589 -State Listen -ErrorAction SilentlyContinue){throw 'A native final server is already live; inspect it first.'}
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not(Test-Path -LiteralPath $PythonPath)){throw 'Existing Python validation runtime required.'}
New-Item -ItemType Directory -Path $campaignPath | Out-Null
$shellPath=(Get-Process -Id $PID).Path
$results=[Collections.Generic.List[object]]::new()
foreach($design in @('duo','cargo')){
    $suffix=if($design -eq 'duo'){'d'}else{'c'};$fresh=$Run+$suffix;$recovery=$fresh+'r'
    Write-Output "STARTING: $design with two native riders; $fresh"
    & $shellPath -NoProfile -File (Join-Path $PSScriptRoot 'test-final-runtime.ps1') -Run $fresh -VehicleProfile -VehicleDesign $design -PythonPath $PythonPath *> (Join-Path $campaignPath "$design-session.log")
    $freshExit=$LASTEXITCODE;$recoveryExit=$null;$oracleExit=$null
    if(Get-NetTCPConnection -LocalPort 25589 -State Listen -ErrorAction SilentlyContinue){throw 'Native final server still live; preserve it before any restart.'}
    if($freshExit -eq 0){
        Write-Output "RECOVERING: $design in a separate native JVM; $recovery"
        & $shellPath -NoProfile -File (Join-Path $PSScriptRoot 'test-final-runtime.ps1') -Run $recovery -VehicleRecoverFromRun $fresh -PythonPath $PythonPath *> (Join-Path $campaignPath "$design-recovery.log")
        $recoveryExit=$LASTEXITCODE
        if(Get-NetTCPConnection -LocalPort 25589 -State Listen -ErrorAction SilentlyContinue){throw 'Native recovery server still live; preserve it before continuing.'}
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
