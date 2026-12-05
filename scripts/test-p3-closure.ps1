param([Parameter(Mandatory)][ValidatePattern('^[a-z0-9_-]{1,6}$')][string]$Run,[string]$PythonPath)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-process.ps1')
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$batchPath=Join-Path $repoPath ".tools/p3-closure-$Run"
if(Test-Path -LiteralPath $batchPath){throw 'Use a fresh identity; preserve previous evidence.'}
if(git -C $repoPath status --porcelain){throw 'Commit the entire harness lot before collection.'}
if(Get-NetTCPConnection -State Listen -LocalPort 25589 -ErrorAction SilentlyContinue){throw 'Preserve the server listening on port25589.'}
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not (Test-Path -LiteralPath $PythonPath)){throw 'Existing Python/Pillow runtime required.'}
New-Item -ItemType Directory -Path $batchPath | Out-Null
$source=(git -C $repoPath rev-parse HEAD).Trim();$shellPath=(Get-Process -Id $PID).Path
$jar=Get-LotfArtifactPath -RepositoryRoot $repoPath;$hash=(Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash
$checks=[Collections.Generic.List[object]]::new()
function Check([string]$Name,[string]$Executable,[string[]]$Arguments){
    Write-Host "COLLECTING: $Name";$child=Invoke-LotfProcess -Executable $Executable -Arguments $Arguments -WorkingDirectory $repoPath -LogPath (Join-Path $batchPath "$Name.log")
    $checks.Add(@{name=$Name;exitCode=$child.exitCode;child=$child})
    @{run=$Run;source=$source;jarSha256=$hash;checks=$checks.ToArray();globalV1Certified=$false} | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $batchPath 'result.json')
    Write-Host "COLLECTED: $Name exit=$($child.exitCode)";return ($child.exitCode -eq 0)
}
$compiled=Check 'compile-harness-only' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'gradle.ps1'),'compileGameTestJava','--console=plain')
if(-not $compiled){throw 'Collect compiler errors before using an old harness.'}
if((Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash -ne $hash){throw 'Harness compilation must preserve the production candidate.'}
if(-not (Check 'candidate-byte-preflight' $PythonPath @((Join-Path $PSScriptRoot 'check-final-runtime.py'),'--artifact-only'))){throw 'Current production bytes must match the preserved candidate.'}
$native="$Run-v";$recovery="$Run-r"
$observed=Check 'vehicle-native-sequence' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',$native,'-VehicleProfile','-PythonPath',$PythonPath)
if($observed){
    $reloaded=Check 'vehicle-native-recovery' $shellPath @('-NoProfile','-File',(Join-Path $PSScriptRoot 'test-final-runtime.ps1'),'-Run',$recovery,'-VehicleRecoverFromRun',$native,'-PythonPath',$PythonPath)
    if($reloaded){$null=Check 'vehicle-independent-oracle' $PythonPath @((Join-Path $PSScriptRoot 'check-final-vehicle.py'),$native,$recovery)}
}
if(@($checks|Where-Object {$_.exitCode -ne 0}).Count -or $checks.Count -ne 5){throw "Grouped vehicle collection failed or has unexecuted dependencies; preserve $batchPath before corrections."}
Write-Output 'COLLECTED: vehicle native sequence/recovery and oracle passed in their declared fixture scope.'
