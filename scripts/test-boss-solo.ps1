param(
    [ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run = 'bs1',
    [ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$TemplateRun = 'bn6',
    [switch]$Recover,
    [switch]$Fluids,
    [string]$PythonPath = ''
)
$ErrorActionPreference = 'Stop'
$repoPath = [IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
if(-not $PythonPath){
    $runtimePath=(Get-AppxPackage '*CodexPrimaryRuntime*'|Select-Object -First 1).InstallLocation
    if($runtimePath){$PythonPath=Join-Path $runtimePath 'dependencies/python/python.exe'}
}
if(-not $PythonPath -or -not(Test-Path -LiteralPath $PythonPath)){throw 'An existing Python runtime is required.'}
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
$candidateHash=(Get-FileHash -LiteralPath (Get-LotfArtifactPath -RepositoryRoot $repoPath) -Algorithm SHA256).Hash
$source=(git -C $repoPath rev-parse HEAD).Trim()
$profile = Join-Path $repoPath "run-boss-client-solo-$Run"
if (Test-Path -LiteralPath $profile) { throw 'Use a new solo profile and preserve existing worlds.' }
$templateWorld = if ($Recover) { Join-Path $repoPath "run-boss-client-solo-$TemplateRun/saves/BossValidation" } else { Join-Path $repoPath "run-boss-$TemplateRun/world" }
# Refuse a live template: native session.lock must be exclusively accessible before any copy.
$templateLock = Join-Path $templateWorld 'session.lock'
if (Test-Path -LiteralPath $templateLock) {
    $lockProbe = [IO.File]::Open($templateLock, [IO.FileMode]::Open, [IO.FileAccess]::ReadWrite, [IO.FileShare]::None)
    $lockProbe.Dispose()
}
if ($Recover -and -not (Test-Path -LiteralPath (Join-Path $templateWorld 'validation/boss-network-server.nbt'))) { throw 'Recovery requires a previously completed stopped solo.' }
$check = @'
import sys,pathlib
sys.path.insert(0,str(pathlib.Path(sys.argv[1])/'scripts'))
from read_nbt import load
tag=load(pathlib.Path(sys.argv[2])/'level.dat')
assert ('Player' in tag['Data']) == (sys.argv[3]=='True'),'Template player mode mismatch'
'@
& $PythonPath -c $check $repoPath $templateWorld ([string][bool]$Recover)
if ($LASTEXITCODE -ne 0) { throw 'Dedicated world metadata template is unsuitable.' }
& (Join-Path $PSScriptRoot 'test-travel-network.ps1') -Run $Run -PrepareOnly
$launch = Get-Content -LiteralPath (Join-Path $repoPath '.tools/travel-network-launch.json') -Raw | ConvertFrom-Json
$template = Get-Content -LiteralPath (Join-Path $repoPath 'build/moddev/clientTwoRunProgramArgs.txt') -Raw
$marker = $template.IndexOf('# User Supplied Program Arguments'); if ($marker -lt 0) { throw 'Pinned program argument template changed.' }
$world = Join-Path $profile 'saves/BossValidation'; New-Item -ItemType Directory -Path $world -Force | Out-Null
# Only generation/settings metadata: no player, receipt, fixture block or previous proof is copied.
if ($Recover) {
    # Preserve the source. Reproduce native owner loading from a complete stopped solo copy.
    Get-ChildItem -LiteralPath $templateWorld -Force | Copy-Item -Destination $world -Recurse
    if (Test-Path -LiteralPath (Join-Path $world 'validation/boss-solo-recovered.nbt')) { throw 'Owner save probe must not overwrite an existing proof.' }

} else {
    Copy-Item -LiteralPath (Join-Path $templateWorld 'level.dat') -Destination (Join-Path $world 'level.dat')
}
@'
version:3955
onboardAccessibility:false
renderDistance:3
simulationDistance:5
maxFps:30
pauseOnLostFocus:false
fullscreen:false
enableVsync:false
lang:fr_fr
tutorialStep:none
'@ | Set-Content -LiteralPath (Join-Path $profile 'options.txt') -Encoding ascii
$programFile = Join-Path $repoPath ".tools/boss-solo-$Run-args.txt"
($template.Substring(0, $marker) + "# User Supplied Program Arguments`n--username`nForceTesterSolo`n--quickPlaySingleplayer`nBossValidation`n--width`n1280`n--height`n720`n") | Set-Content -LiteralPath $programFile -Encoding utf8NoBOM
$arguments = [Collections.Generic.List[string]]::new(); foreach ($arg in $launch.arguments) { $arguments.Add([string]$arg) }
$mainIndex = $arguments.IndexOf('net.neoforged.devlaunch.Main'); if ($mainIndex -lt 0) { throw 'Unexpected native client entry point.' }
foreach ($arg in @('-Xms256M', '-Xmx2048M', '-Dlotf.validation.bossNetwork=true', '-Dlotf.validation.bossSolo=true', '-Dlotf.dev.display=3')) { $arguments.Insert($mainIndex, $arg) }
if ($Fluids) { $arguments.Insert($mainIndex, '-Dlotf.validation.bossFluids=true') }
if ($Recover) { $arguments.Insert($mainIndex, '-Dlotf.validation.bossSoloRecover=true') }
$arguments[$arguments.Count - 1] = '@' + $programFile.Replace('\', '\\')
$info = [Diagnostics.ProcessStartInfo]::new(); $info.FileName = Join-Path $repoPath '.tools/java-client-two/bin/java.exe'
foreach ($arg in $arguments) { $info.ArgumentList.Add($arg) }
foreach ($entry in $launch.environment.PSObject.Properties) { $info.Environment[$entry.Name] = [string]$entry.Value }
$info.WorkingDirectory = $profile; $info.UseShellExecute = $false; $info.CreateNoWindow = $true; $info.RedirectStandardOutput = $true; $info.RedirectStandardError = $true
$client = [Diagnostics.Process]::new(); $client.StartInfo = $info; $client.Start() | Out-Null; $null = $client.Handle
$out = $client.StandardOutput.ReadToEndAsync(); $err = $client.StandardError.ReadToEndAsync(); Write-Output "STARTED: native solo PID=$($client.Id)"
$forced = $false
try {
    $deadline = (Get-Date).AddSeconds(900)
    while (-not $client.HasExited -and (Get-Date) -lt $deadline) {
        $client.WaitForExit(1000) | Out-Null
    }
    if (-not $client.HasExited) { $forced = $true; $client.Kill(); $client.WaitForExit(5000) | Out-Null; throw 'Solo timed out; stopped the owned test process.' }
} finally {
    ($out.GetAwaiter().GetResult() + $err.GetAwaiter().GetResult()) | Set-Content -LiteralPath (Join-Path $repoPath ".tools/boss-solo-$Run-console.log")
    $exitCode = $client.ExitCode
    @{run=$Run;templateRun=$TemplateRun;recover=[bool]$Recover;profile=$profile;pid=$client.Id;exitCode=$exitCode;forced=$forced;source=$source;jarSha256=$candidateHash;display=3;finishedUtc=[DateTime]::UtcNow.ToString('O')} | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $repoPath ".tools/boss-solo-$Run-result.json")
    $client.Dispose()
}
$serverProof = if ($Recover) { 'validation/boss-solo-recovered.nbt' } else { 'validation/boss-network-server.nbt' }
$clientProof = if ($Recover) { 'validation/boss-solo-recovery-client.nbt' } else { 'validation/boss-network-client.nbt' }
if ($exitCode -ne 0 -or $forced -or -not (Test-Path -LiteralPath (Join-Path $world $serverProof)) -or
        -not (Test-Path -LiteralPath (Join-Path $profile $clientProof))) { throw 'Native boss solo did not produce both proofs and close normally.' }
Write-Output 'OBSERVED: native boss solo and integrated server proofs. Verify contents before declaring success.'
