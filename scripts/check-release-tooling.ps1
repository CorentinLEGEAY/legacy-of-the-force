param([Parameter(Mandatory)][ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run,[string]$PythonPath)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
. (Join-Path $PSScriptRoot 'lotf-process.ps1')
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$root=Join-Path $repoPath ".tools/release-tooling-$Run"
if(Test-Path -LiteralPath $root){throw 'Preserve the previous tooling fixture; choose a fresh run.'}
if(-not $PythonPath){$runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation;if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}}
if(-not $PythonPath -or -not (Test-Path -LiteralPath $PythonPath)){throw 'An existing Python runtime is required.'}
New-Item -ItemType Directory -Path $root | Out-Null
$checks=[Collections.Generic.List[object]]::new();$passed=$false;$failure=$null
function Require([bool]$Value,[string]$Reason){if(-not $Value){throw $Reason}}
function Expect-Exit([string]$Name,[string]$Executable,[string[]]$Arguments,[int]$Expected){
    $result=Invoke-LotfProcess -Executable $Executable -Arguments $Arguments -WorkingDirectory $repoPath -LogPath (Join-Path $root "$Name.log")
    $checks.Add(@{name=$Name;expectedExitCode=$Expected;observedExitCode=$result.exitCode;process=$result})
    Require ($result.exitCode -eq $Expected) "Native process exit mismatch: $Name, expected=$Expected actual=$($result.exitCode)"
    return $result
}
function Write-Properties([string]$Path,[string]$Version){"mod_id=legacyoftheforce`nmod_version=$Version`n" | Set-Content -LiteralPath (Join-Path $Path 'gradle.properties') -Encoding utf8}
function Metadata-Jar([string]$Path,[string]$Id,[string]$Version){
    $zip=[IO.Compression.ZipFile]::Open($Path,[IO.Compression.ZipArchiveMode]::Create)
    try {
        $entry=$zip.CreateEntry('META-INF/neoforge.mods.toml');$writer=[IO.StreamWriter]::new($entry.Open())
        try {$writer.Write("modLoader=`"javafml`"`n[[mods]]`nmodId=`"$Id`"`nversion=`"$Version`"`n")} finally {$writer.Dispose()}
    } finally {$zip.Dispose()}
}
try {
    $powershellPath=(Get-Process -Id $PID).Path
    $null=Expect-Exit 'python-zero' $PythonPath @('-c','raise SystemExit(0)') 0
    $null=Expect-Exit 'python-seven' $PythonPath @('-c','raise SystemExit(7)') 7
    $exitScript=Join-Path $root 'exit-nine.ps1';'exit 9' | Set-Content -LiteralPath $exitScript -Encoding ascii
    $null=Expect-Exit 'powershell-nine' $powershellPath @('-NoProfile','-File',$exitScript) 9
    $null=Expect-Exit 'argparse-two' $PythonPath @((Join-Path $PSScriptRoot 'audit-v1-artifact.py')) 2

    $fixture=Join-Path $root 'fixture with spaces';New-Item -ItemType Directory -Path (Join-Path $fixture 'build/libs') | Out-Null
    $identityScript=Join-Path $root 'identity.py'
    @'
import sys
from pathlib import Path
sys.path.insert(0,sys.argv[1])
from artifact_identity import candidate_jar
print(candidate_jar(Path(sys.argv[2])))
'@ | Set-Content -LiteralPath $identityScript -Encoding utf8
    foreach($version in @('0.1.0-dev','1.0.0')){
        Write-Properties $fixture $version
        $actual=Get-LotfArtifactPath -RepositoryRoot $fixture
        $expected=Join-Path $fixture "build/libs/legacyoftheforce-$version.jar"
        Require ($actual -ceq $expected) 'PowerShell must select the configured artifact exactly.'
        $child=Expect-Exit "identity-$version" $PythonPath @($identityScript,$PSScriptRoot,$fixture) 0
        Require ((Get-Content -LiteralPath $child.log -Raw).Trim() -ceq $actual) 'Python and PowerShell artifact identities must agree.'
        Metadata-Jar $actual 'legacyoftheforce' $version
    }
    foreach($bad in @(@{name='duplicate';value="mod_id=legacyoftheforce`nmod_version=1.0.0`nmod_version=2.0.0"},@{name='path';value="mod_id=legacyoftheforce`nmod_version=../../outside"})){
        $bad.value | Set-Content -LiteralPath (Join-Path $fixture 'gradle.properties') -Encoding utf8
        $rejected=$false;try {$null=Get-LotfArtifactPath -RepositoryRoot $fixture}catch{$rejected=$true}
        Require $rejected 'PowerShell must reject duplicate or unsafe artifact properties.'
        $null=Expect-Exit ("identity-"+$bad.name) $PythonPath @($identityScript,$PSScriptRoot,$fixture) 1
    }
    Write-Properties $fixture '1.0.0'
    $source=Get-LotfArtifactPath -RepositoryRoot $fixture
    $old=Join-Path $fixture 'build/libs/legacyoftheforce-0.1.0-dev.jar';$oldHash=(Get-FileHash -LiteralPath $old -Algorithm SHA256).Hash
    $archive=Join-Path $fixture ".tools/candidates/$oldHash.jar";New-Item -ItemType Directory -Path (Split-Path -Parent $archive) | Out-Null
    Copy-Item -LiteralPath $old -Destination $archive
    $mods=Join-Path $fixture 'mods';New-Item -ItemType Directory -Path $mods | Out-Null
    Copy-Item -LiteralPath $old -Destination $mods
    $installed=Install-LotfPackagedArtifact -RepositoryRoot $fixture -SourceJar $source -ModsDirectory $mods
    Require ($installed.disabledPriorArtifacts.Count -eq 1) 'The archived prior version must be disabled once.'
    Require ((Get-FileHash -LiteralPath $installed.disabledPriorArtifacts[0].disabled -Algorithm SHA256).Hash -eq $oldHash) 'The prior artifact bytes must be preserved.'
    Require (@(Get-ChildItem -LiteralPath $mods -Filter '*.jar').Count -eq 1) 'Only the configured artifact may remain active.'
    Require ((Get-FileHash -LiteralPath $installed.path -Algorithm SHA256).Hash -eq (Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash) 'The configured bytes must be installed exactly.'
    $checks.Add(@{name='versioned-installation-fixture';scope='synthetic metadata ZIPs only';passed=$true;installation=$installed})
    $blocked=Join-Path $fixture 'blocked mods';New-Item -ItemType Directory -Path $blocked | Out-Null
    Copy-Item -LiteralPath $old -Destination $blocked
    $canary=Join-Path $blocked 'other-mod.jar';Metadata-Jar $canary 'other_mod' '1.0.0';$canaryHash=(Get-FileHash -LiteralPath $canary -Algorithm SHA256).Hash
    $rejected=$false;try {$null=Install-LotfPackagedArtifact -RepositoryRoot $fixture -SourceJar $source -ModsDirectory $blocked}catch{$rejected=$true}
    Require $rejected 'Another mod must cause a preflight refusal.'
    Require ((Get-FileHash -LiteralPath $canary -Algorithm SHA256).Hash -eq $canaryHash -and (Get-FileHash -LiteralPath (Join-Path $blocked 'legacyoftheforce-0.1.0-dev.jar') -Algorithm SHA256).Hash -eq $oldHash) 'Both original files must survive refusal unchanged.'
    Require (@(Get-ChildItem -LiteralPath $blocked -Filter '*.disabled-*').Count -eq 0 -and -not (Test-Path -LiteralPath (Join-Path $blocked 'legacyoftheforce-1.0.0.jar'))) 'No mutation may precede the complete preflight.'
    $checks.Add(@{name='other-mod-canary';passed=$true;sha256=$canaryHash})

    $candidate=Get-LotfArtifactPath -RepositoryRoot $repoPath
    Assert-LotfJarIdentity -Path $candidate -ModId 'legacyoftheforce' -ExpectedVersion (Get-LotfArtifactIdentity -RepositoryRoot $repoPath).Version
    $audit=Expect-Exit 'actual-candidate-static-audit' $PythonPath @((Join-Path $PSScriptRoot 'audit-v1-artifact.py'),$candidate) 0
    $data=Get-Content -LiteralPath $audit.log -Raw | ConvertFrom-Json
    Require ($data.jarSha256.ToUpperInvariant() -eq (Get-FileHash -LiteralPath $candidate -Algorithm SHA256).Hash) 'The static audit must identify the actual candidate.'
    $passed=$true
} catch {$failure=$_.ToString();throw}
finally {
    @{run=$Run;source=(git -C $repoPath rev-parse HEAD).Trim();passed=$passed;failure=$failure;checks=$checks.ToArray();scope='process exits, versioned packaging fixtures and one static audit; no Minecraft boot';finishedUtc=[DateTime]::UtcNow.ToString('O')} |
        ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $root 'result.json')
}
Write-Output "PASS: targeted release tooling and static candidate audit. $root/result.json"
