param([Parameter(Mandatory)][ValidatePattern('^[a-z0-9_-]{1,6}$')][string]$Run,[string]$PythonPath)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
. (Join-Path $PSScriptRoot 'lotf-process.ps1')
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$batchPath=Join-Path $repoPath ".tools/p5-closure-$Run"
if(Test-Path -LiteralPath $batchPath){throw 'Use a fresh identity; preserve previous evidence.'}
if(git -C $repoPath status --porcelain){throw 'Commit the entire development lot before collection.'}
if(Get-NetTCPConnection -State Listen -LocalPort 25589 -ErrorAction SilentlyContinue){throw 'Preserve the server listening on port25589.'}
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not (Test-Path -LiteralPath $PythonPath)){throw 'An existing Python/Pillow runtime is required.'}
New-Item -ItemType Directory -Path $batchPath | Out-Null
$shellPath=(Get-Process -Id $PID).Path;$source=(git -C $repoPath rev-parse HEAD).Trim()
$checks=[Collections.Generic.List[object]]::new()
function Save-Results {
    @{run=$Run;source=$source;checks=$checks.ToArray();updatedUtc=[DateTime]::UtcNow.ToString('O');globalV1Certified=$false} |
        ConvertTo-Json -Depth 7 | Set-Content -LiteralPath (Join-Path $batchPath 'result.json')
}
function Check([string]$Name,[string]$Executable,[string[]]$Arguments){
    Write-Host "COLLECTING: $Name";$child=$null;$errorText=$null;$code=1
    try {$child=Invoke-LotfProcess -Executable $Executable -Arguments $Arguments -WorkingDirectory $repoPath -LogPath (Join-Path $batchPath "$Name.log");$code=$child.exitCode}
    catch {$errorText=$_.ToString()}
    $checks.Add(@{name=$Name;exitCode=$code;failure=$errorText;child=$child});Save-Results
    Write-Host "COLLECTED: $Name exit=$code";return ($code -eq 0)
}
$gameDirectory="run-gametest-p5-$Run"
if(Test-Path -LiteralPath (Join-Path $repoPath $gameDirectory)){throw 'Preserve the existing GameTest world.'}
$built=Check 'build-and-regression' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'gradle.ps1'),'build','compileGameTestJava','runGameTestServer',"-PlotfGameTestDirectory=$gameDirectory",'--continue','--console=plain')
if(-not $built){throw 'Collect the compiler/suite errors before using a stale candidate.'}
$jar=Get-LotfArtifactPath -RepositoryRoot $repoPath
$audit=Check 'artifact-audit' $PythonPath @((Join-Path $PSScriptRoot 'audit-v1-artifact.py'),$jar)
$bytes=Check 'artifact-byte-preflight' $PythonPath @((Join-Path $PSScriptRoot 'check-final-runtime.py'),'--artifact-only')
if(-not $audit -or -not $bytes){throw 'Candidate identity or packaging failed; no stale native campaign launched.'}
$hash=(Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash;$archive=Join-Path $repoPath ".tools/candidates/$hash.jar"
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $archive) | Out-Null
if(-not (Test-Path -LiteralPath $archive)){Copy-Item -LiteralPath $jar -Destination $archive}
if((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash -ne $hash){throw 'Preserved candidate bytes differ.'}
@{source=$source;jarSha256=$hash;archive=$archive} | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $batchPath 'candidate.json')
$native="$Run-s";$recovery="$Run-r"
$observed=Check 'systems-native-sequence' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',$native,'-SystemsProfile','-PythonPath',$PythonPath)
if($observed){
    $reloaded=Check 'systems-native-recovery' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',$recovery,'-SystemsRecoverFromRun',$native,'-PythonPath',$PythonPath)
    if($reloaded){$null=Check 'systems-independent-oracle' $PythonPath @((Join-Path $PSScriptRoot 'check-final-systems.py'),$native,$recovery)}
}
$installed=Check 'installed-server-two-boots' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-packaged-server.ps1'),'-Run',"$Run-p")
if($installed){$null=Check 'installed-server-oracle' $PythonPath @((Join-Path $PSScriptRoot 'check-packaged-server.py'),"$Run-p")}
Save-Results
if(@($checks|Where-Object {$_.exitCode -ne 0}).Count -or $checks.Count -ne 8){throw "Grouped systems collection failed or has unexecuted dependencies; preserve $batchPath before corrections."}
Write-Output 'COLLECTED: targeted advanced systems and recovery passed in their declared fixture scope; review before phase validation.'
