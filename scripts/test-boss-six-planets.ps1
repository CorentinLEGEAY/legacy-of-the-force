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
function Boss-PortOpen {return @([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()|Where-Object Port -eq 25588).Count -gt 0}
if(Boss-PortOpen){throw 'Boss test port is already in use; inspect the current owner.'}
if(-not $PythonPath){
    $runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation
    if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}
}
if(-not $PythonPath -or -not(Test-Path -LiteralPath $PythonPath)){throw 'An existing Python runtime is required for independent verification.'}
New-Item -ItemType Directory -Path $campaignPath | Out-Null
$results=[Collections.Generic.List[object]]::new()
$shellPath=(Get-Process -Id $PID).Path
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
$source=(git -C $repoPath rev-parse HEAD).Trim()
$candidateHash=(Get-FileHash -LiteralPath (Get-LotfArtifactPath -RepositoryRoot $repoPath) -Algorithm SHA256).Hash
& $PythonPath (Join-Path $PSScriptRoot 'check-final-runtime.py') --artifact-only > (Join-Path $campaignPath 'artifact-initial.json')
if($LASTEXITCODE -ne 0){throw 'Packaged candidate does not match prepared native outputs.'}
$harnessRoot=Join-Path $repoPath 'build/classes/java/gameTest'
$harnessHashes=@(Get-ChildItem -LiteralPath $harnessRoot -File -Recurse | ForEach-Object {@{path=[IO.Path]::GetRelativePath($harnessRoot,$_.FullName);sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}})
if($source -notmatch '^[0-9a-f]{40}$' -or $harnessHashes.Count -eq 0){throw 'Exact source and compiled harness are required.'}
@{schemaVersion=1;source=$source;jarSha256=$candidateHash;harness=$harnessHashes;startedUtc=[DateTime]::UtcNow.ToString('O')} | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath (Join-Path $campaignPath 'candidate-inputs.json') -Encoding utf8NoBOM
function Invoke-BossCase([string]$Identity,[string]$Planet){
    $info=[Diagnostics.ProcessStartInfo]::new();$info.FileName=$shellPath;$info.WorkingDirectory=$repoPath
    $info.UseShellExecute=$false;$info.CreateNoWindow=$true;$info.RedirectStandardOutput=$true;$info.RedirectStandardError=$true
    foreach($arg in @('-NonInteractive','-NoProfile','-File',(Join-Path $PSScriptRoot 'test-boss-network.ps1'),'-Run',$Identity,'-Planet',$Planet,'-Campaign','-CancelPath',$cancelPath)){$info.ArgumentList.Add($arg)}
    $nativeRunner=[Diagnostics.Process]::Start($info);$nativeOutput=$nativeRunner.StandardOutput.ReadToEndAsync();$nativeError=$nativeRunner.StandardError.ReadToEndAsync()
    $nativeRunner.WaitForExit();$nativeExit=$nativeRunner.ExitCode
    [IO.File]::WriteAllText((Join-Path $campaignPath "$Planet-session.log"),$nativeOutput.GetAwaiter().GetResult()+$nativeError.GetAwaiter().GetResult());$nativeRunner.Dispose();return $nativeExit
}
$cancelPath=Join-Path $campaignPath 'stop.requested'
foreach($planet in $Planets){
    if(Test-Path -LiteralPath $cancelPath){break}
    $caseRun=$Run+([array]::IndexOf($allPlanets,$planet)+1).ToString('00')
    Write-Output "STARTING: $planet, two genuine clients, generated arenas; case=$caseRun"
    $scenarioExit=Invoke-BossCase -Identity $caseRun -Planet $planet
    $oracleExit=$null
    if($scenarioExit -eq 0){
        & $PythonPath (Join-Path $PSScriptRoot 'check-boss-planet-network.py') $caseRun --planet $planet 1> (Join-Path $campaignPath "$planet-oracle.json") 2> (Join-Path $campaignPath "$planet-oracle-error.log")
        $oracleExit=$LASTEXITCODE
    }
    $results.Add(@{planet=$planet;run=$caseRun;scenarioExit=$scenarioExit;oracleExit=$oracleExit;passed=($scenarioExit -eq 0 -and $oracleExit -eq 0)})
    @{run=$Run;source=$source;jarSha256=$candidateHash;scope='initial equipment and placement fixtures, genuine two-socket combat';cases=$results.ToArray();stopped=(Test-Path -LiteralPath $cancelPath);complete=$false} |
        ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $campaignPath 'result.json') -Encoding utf8NoBOM
    Write-Output "COLLECTED: $planet scenarioExit=$scenarioExit oracleExit=$oracleExit"
    # Continue independent worlds to collect failures together; never overlap servers on this port.
    if(Boss-PortOpen){throw 'A server remains live after the case; preserve it and inspect before continuing.'}
}
& $PythonPath (Join-Path $PSScriptRoot 'check-final-runtime.py') --artifact-only > (Join-Path $campaignPath 'artifact-final.json')
if($LASTEXITCODE -ne 0 -or (Get-FileHash -LiteralPath (Get-LotfArtifactPath -RepositoryRoot $repoPath) -Algorithm SHA256).Hash -ne $candidateHash){throw 'Candidate changed during the campaign; retain all cases without a frozen-input claim.'}
foreach($entry in $harnessHashes){if((Get-FileHash -LiteralPath (Join-Path $harnessRoot $entry.path) -Algorithm SHA256).Hash -ne $entry.sha256){throw 'Compiled harness changed during collection.'}}
if(@(Get-ChildItem -LiteralPath $harnessRoot -File -Recurse).Count -ne $harnessHashes.Count){throw 'Compiled harness shape changed during collection.'}
@{run=$Run;source=$source;jarSha256=$candidateHash;frozenInputs=$true;scope='initial equipment and placement fixtures, genuine two-socket combat';cases=$results.ToArray();stopped=(Test-Path -LiteralPath $cancelPath);complete=($results.Count -eq 6 -and @($results|Where-Object{-not $_.passed}).Count -eq 0)} |
    ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $campaignPath 'result.json') -Encoding utf8NoBOM
if(@($results|Where-Object{-not $_.passed}).Count -gt 0){throw 'Campaign has failures; inspect all preserved cases before grouped corrections.'}
Write-Output "OBSERVED: $($results.Count) planet pairs independently verified; no claim of terminal voyages or survival from zero."
