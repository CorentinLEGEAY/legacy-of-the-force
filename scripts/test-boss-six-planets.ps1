param(
    [ValidatePattern('^[a-z0-9_-]{1,8}$')][string]$Run='fv1pn',
    [ValidateSet('ilum','tatooine','endor','mustafar','dagobah','jedha')][string[]]$Planets=@('ilum','tatooine','endor','mustafar','dagobah','jedha'),
    [string]$PythonPath=''
)
$ErrorActionPreference='Stop'
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$allPlanets=@('ilum','tatooine','endor','mustafar','dagobah','jedha')
if(@($Planets|Select-Object -Unique).Count -ne $Planets.Count){throw 'Duplicate planet cases are not allowed.'}
$campaignPath=Join-Path $repoPath ".tools/boss-six-$Run"
if(Test-Path -LiteralPath $campaignPath){throw 'Preserve the previous campaign; choose a fresh run.'}
if(Get-NetTCPConnection -LocalPort 25588 -State Listen -ErrorAction SilentlyContinue){throw 'Boss test port is already in use; inspect the current owner.'}
if(-not $PythonPath){
    $runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation
    if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}
}
if(-not $PythonPath -or -not(Test-Path -LiteralPath $PythonPath)){throw 'An existing Python runtime is required for independent verification.'}
New-Item -ItemType Directory -Path $campaignPath | Out-Null
$results=[Collections.Generic.List[object]]::new()
$shellPath=(Get-Process -Id $PID).Path
$cancelPath=Join-Path $campaignPath 'stop.requested'
foreach($planet in $Planets){
    if(Test-Path -LiteralPath $cancelPath){break}
    $caseRun=$Run+([array]::IndexOf($allPlanets,$planet)+1).ToString('00')
    Write-Output "STARTING: $planet, two genuine clients, generated arenas; case=$caseRun"
    & $shellPath -NoProfile -File (Join-Path $PSScriptRoot 'test-boss-network.ps1') -Run $caseRun -Planet $planet -Campaign -CancelPath $cancelPath *> (Join-Path $campaignPath "$planet-session.log")
    $scenarioExit=$LASTEXITCODE
    $oracleExit=$null
    if($scenarioExit -eq 0){
        & $PythonPath (Join-Path $PSScriptRoot 'check-boss-planet-network.py') $caseRun --planet $planet 1> (Join-Path $campaignPath "$planet-oracle.json") 2> (Join-Path $campaignPath "$planet-oracle-error.log")
        $oracleExit=$LASTEXITCODE
    }
    $results.Add(@{planet=$planet;run=$caseRun;scenarioExit=$scenarioExit;oracleExit=$oracleExit;passed=($scenarioExit -eq 0 -and $oracleExit -eq 0)})
    @{run=$Run;scope='initial equipment and placement fixtures, genuine two-socket combat';cases=$results.ToArray();stopped=(Test-Path -LiteralPath $cancelPath);complete=($results.Count -eq 6 -and @($results|Where-Object{-not $_.passed}).Count -eq 0)} |
        ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $campaignPath 'result.json') -Encoding utf8NoBOM
    Write-Output "COLLECTED: $planet scenarioExit=$scenarioExit oracleExit=$oracleExit"
    # Continue independent worlds to collect failures together; never overlap servers on this port.
    if(Get-NetTCPConnection -LocalPort 25588 -State Listen -ErrorAction SilentlyContinue){throw 'A server remains live after the case; preserve it and inspect before continuing.'}
}
if(@($results|Where-Object{-not $_.passed}).Count -gt 0){throw 'Campaign has failures; inspect all preserved cases before grouped corrections.'}
Write-Output "OBSERVED: $($results.Count) planet pairs independently verified; no claim of terminal voyages or survival from zero."
