param([Parameter(Mandatory)][ValidatePattern('^[a-z0-9_-]{1,8}$')][string]$Run,[string]$PythonPath)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
. (Join-Path $PSScriptRoot 'lotf-process.ps1')
$powershellPath=(Get-Process -Id $PID).Path
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$batchPath=Join-Path $repoPath ".tools/final-batch-$Run"
if(Test-Path -LiteralPath $batchPath){throw 'Use a fresh batch ID; preserve previous results.'}
if(git -C $repoPath status --porcelain){throw 'Commit the entire development lot before the final batch.'}
$gameDirectory="run-gametest-final-$Run"
if(Test-Path -LiteralPath (Join-Path $repoPath $gameDirectory)){throw 'Preserve the previous native GameTest world.'}
if(Get-NetTCPConnection -State Listen -LocalPort 25589 -ErrorAction SilentlyContinue){throw 'An existing native server owns port25589; preserve it.'}
if(-not $PythonPath){
    $runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation
    if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}
}
if(-not $PythonPath -or -not (Test-Path -LiteralPath $PythonPath)){throw 'An existing Python/Pillow runtime is required.'}
New-Item -ItemType Directory -Path $batchPath | Out-Null
$source=(git -C $repoPath rev-parse HEAD).Trim()
$results=[Collections.Generic.List[object]]::new()
$started=[DateTime]::UtcNow.ToString('O')
function Save-Batch {
    @{run=$Run;source=$source;startedUtc=$started;updatedUtc=[DateTime]::UtcNow.ToString('O');checks=$results.ToArray();globalV1Certified=$false} |
        ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $batchPath 'result.json')
}
function Invoke-Check([string]$Name,[string]$Executable,[string[]]$Arguments){
    $log=Join-Path $batchPath "$Name.log"
    $checkStarted=[DateTime]::UtcNow.ToString('O');$failure=$null;$code=0
    Write-Host "COLLECTING: $Name"
    $child=$null
    try { $child=Invoke-LotfProcess -Executable $Executable -Arguments $Arguments -WorkingDirectory $repoPath -LogPath $log; $code=$child.exitCode }
    catch {$code=1;$failure=$_.ToString();$failure | Add-Content -LiteralPath $log}
    $results.Add(@{name=$Name;exitCode=$code;failure=$failure;child=$child;log=$log;startedUtc=$checkStarted;finishedUtc=[DateTime]::UtcNow.ToString('O')})
    Save-Batch
    Write-Host "COLLECTED: $Name exit=$code"
    return ($code -eq 0)
}
function Skip-Check([string]$Name,[string]$Reason){$results.Add(@{name=$Name;skipped=$true;reason=$Reason;exitCode=$null});Save-Batch}

# --continue collects independent test failures before any repair; compilation remains a real prerequisite.
$buildPassed=Invoke-Check 'build-and-suites' $powershellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'gradle.ps1'),'build','compileGameTestJava','runGameTestServer',"-PlotfGameTestDirectory=$gameDirectory",'--continue','--console=plain')
$buildLog=Get-Content -LiteralPath (Join-Path $batchPath 'build-and-suites.log') -Raw
if(-not $buildPassed){
    Skip-Check 'native-campaigns' 'The consolidated build/suites failed: preserve their collected errors before launching a candidate.'
    throw "Build prerequisite failed. Preserve $batchPath and repair the collected errors."
}
$jar=Get-LotfArtifactPath -RepositoryRoot $repoPath
$artifactPassed=Invoke-Check 'artifact-byte-preflight' $PythonPath @((Join-Path $PSScriptRoot 'check-final-runtime.py'),'--artifact-only')
$auditPassed=Invoke-Check 'artifact-audit' $PythonPath @((Join-Path $PSScriptRoot 'audit-v1-artifact.py'),$jar)
if($artifactPassed -and $auditPassed){
    $jarHash=(Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash
    $candidatePath=Join-Path $repoPath ".tools/candidates/$jarHash.jar"
    New-Item -ItemType Directory -Path (Split-Path -Parent $candidatePath) -Force | Out-Null
    if(-not (Test-Path -LiteralPath $candidatePath)){Copy-Item -LiteralPath $jar -Destination $candidatePath}
    if((Get-FileHash -LiteralPath $candidatePath -Algorithm SHA256).Hash -ne $jarHash){throw 'Preserved candidate bytes differ.'}
    @{source=$source;sha256=$jarHash;archive=$candidatePath} | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $batchPath 'candidate.json')
    $installed=Invoke-Check 'installed-server-two-boots' $powershellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-packaged-server.ps1'),'-Run',"$Run-p")
    if($installed){$null=Invoke-Check 'installed-server-oracle' $PythonPath @((Join-Path $PSScriptRoot 'check-packaged-server.py'),"$Run-p")}
    else {Skip-Check 'installed-server-oracle' 'The standalone server did not finish normally.'}
    $cutPassed=Invoke-Check 'native-group-journey-and-process-cut' $powershellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',"$Run-g",'-GroupCut','-PythonPath',$PythonPath)
    if($cutPassed){
        $recovered=Invoke-Check 'native-group-new-jvm-recovery' $powershellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',"$Run-r",'-GroupRecoverFromRun',"$Run-g",'-PythonPath',$PythonPath)
        if($recovered){$null=Invoke-Check 'native-group-independent-oracle' $PythonPath @((Join-Path $PSScriptRoot 'check-final-groups.py'),"$Run-g","$Run-r")}
        else {Skip-Check 'native-group-independent-oracle' 'Separate recovery did not finish; preserve both worlds.'}
    }else{
        Skip-Check 'native-group-new-jvm-recovery' 'No fully observed owned process cut: do not certify another source.'
        Skip-Check 'native-group-independent-oracle' 'No complete native pair to reconcile.'
    }
    # The new full-envelope reach guard changes per-tick group work; measure this candidate once.
    $loadPassed=Invoke-Check 'native32-load-current-range-guard' $powershellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',"$Run-l",'-LoadProfile','-PythonPath',$PythonPath)
    if($loadPassed){$null=Invoke-Check 'native32-load-oracle' $PythonPath @((Join-Path $PSScriptRoot 'check-final-load.py'),"$Run-l")}
    else {Skip-Check 'native32-load-oracle' 'The current candidate load collection did not finish normally.'}
}else{Skip-Check 'native-campaigns' 'The packaged bytes or static artifact audit do not match the candidate.'}
Save-Batch
if(@($results|Where-Object {$_.skipped -or $_.exitCode -ne 0}).Count){throw "Final batch collected errors or missing prerequisites. Review $batchPath/result.json before grouped repairs."}
Write-Output "COLLECTED: all selected final checks passed. Review raw evidence and P0-P7 requirements before any release claim. $batchPath"
