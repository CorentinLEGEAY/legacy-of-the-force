param([ValidatePattern('^rg[a-z0-9]{1,10}$')][string]$Run='rg10',[switch]$SitesOnly,[switch]$RemainingOnly,[switch]$ChangedOnly,[switch]$UiOnly,[switch]$PolishOnly,[switch]$DevelopmentOnly,[switch]$IncludeSites,[switch]$FleetOnly,[switch]$WalkOnly,[switch]$CharactersOnly,[ValidatePattern('^(boss|person|speeder|ui|site)_[a-z0-9_]+$')][string[]]$Subjects=@(),[switch]$StopServerWhenDone)
$ErrorActionPreference='Stop'
if($WalkOnly -and ($SitesOnly -or $RemainingOnly -or $ChangedOnly -or $UiOnly -or $PolishOnly -or $DevelopmentOnly -or $IncludeSites -or $FleetOnly)){throw 'Native walking needs its own exclusive review scope.'}
if($CharactersOnly -and ($WalkOnly -or $SitesOnly -or $RemainingOnly -or $ChangedOnly -or $UiOnly -or $PolishOnly -or $DevelopmentOnly -or $IncludeSites -or $FleetOnly)){throw 'Character review needs its own exclusive capture scope.'}
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
$repoPath=[IO.Path]::GetFullPath((Split-Path $PSScriptRoot -Parent))
$profile=Join-Path $repoPath "run-global-client-$Run"
if(Test-Path -LiteralPath $profile){throw 'Preserve prior native screenshots; choose a fresh profile'}
$jar=Get-LotfArtifactPath -RepositoryRoot $repoPath
$hash=(Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash
New-Item -ItemType Directory -Path $profile | Out-Null
@'
version:3955
onboardAccessibility:false
renderDistance:8
simulationDistance:5
maxFps:260
pauseOnLostFocus:false
fullscreen:false
enableVsync:true
lang:fr_fr
guiScale:2
tutorialStep:none
'@ | Set-Content -LiteralPath (Join-Path $profile 'options.txt') -Encoding ascii
$launch=Get-Content -LiteralPath (Join-Path $repoPath '.tools/travel-network-launch.json') -Raw | ConvertFrom-Json
$template=[IO.File]::ReadAllText((Join-Path $repoPath 'build/moddev/clientTwoRunProgramArgs.txt')).Replace('ForceTesterTwo','FinalOne').Replace('127.0.0.1:25587','127.0.0.1:25589')
$program=Join-Path $repoPath ".tools/global-$Run/client.args"
New-Item -ItemType Directory -Force -Path (Split-Path $program -Parent) | Out-Null
[IO.File]::WriteAllText($program,$template+"`n--width`n1280`n--height`n720`n",[Text.UTF8Encoding]::new($false))
$source=(git -C $repoPath rev-parse HEAD).Trim()
$arguments=[Collections.Generic.List[string]]::new()
foreach($arg in $launch.arguments){$arguments.Add([string]$arg)}
$main=$arguments.IndexOf('net.neoforged.devlaunch.Main');if($main -lt 0){throw 'Native launcher main missing'}
$artFlag=(-not $WalkOnly).ToString().ToLowerInvariant()
foreach($arg in @('-Xms256M','-Xmx2048M','-Dlotf.dev.display=3',"-Dlotf.validation.globalArt=$artFlag","-Dlotf.validation.designSource=$source","-Dlotf.validation.designJar=$hash")){$arguments.Insert($main,$arg)}
if($WalkOnly){$arguments.Insert($main,'-Dlotf.validation.globalWalk=true')}
if($SitesOnly){$arguments.Insert($main,'-Dlotf.validation.globalSitesOnly=true')}
if($CharactersOnly){$arguments.Insert($main,'-Dlotf.validation.globalCharactersOnly=true')}
if($Subjects.Count){$arguments.Insert($main,'-Dlotf.validation.globalSubjects='+($Subjects -join ','))}
if($RemainingOnly){$arguments.Insert($main,'-Dlotf.validation.globalRemainingOnly=true')}
if($ChangedOnly){$arguments.Insert($main,'-Dlotf.validation.globalChangedOnly=true')}
if($UiOnly){$arguments.Insert($main,'-Dlotf.validation.globalUiOnly=true')}
if($PolishOnly){$arguments.Insert($main,'-Dlotf.validation.globalPolishOnly=true')}
if($DevelopmentOnly){$arguments.Insert($main,'-Dlotf.validation.globalDevelopmentOnly=true')}
if($FleetOnly){$arguments.Insert($main,'-Dlotf.validation.globalFleetOnly=true')}
if($IncludeSites){$arguments.Insert($main,'-Dlotf.validation.globalIncludeSites=true')}
if($StopServerWhenDone){$arguments.Insert($main,'-Dlotf.validation.globalStopServer=true')}
$arguments[$arguments.Count-1]='@'+$program.Replace('\','\\')
$info=[Diagnostics.ProcessStartInfo]::new();$info.FileName=Join-Path $repoPath '.tools/java-client-one/bin/java.exe';$info.WorkingDirectory=$profile
$info.UseShellExecute=$false;$info.CreateNoWindow=$true;$info.RedirectStandardOutput=$true;$info.RedirectStandardError=$true
foreach($arg in $arguments){$info.ArgumentList.Add($arg)}
foreach($entry in $launch.environment.PSObject.Properties){$info.Environment[$entry.Name]=[string]$entry.Value}
$client=[Diagnostics.Process]::Start($info);$stdout=$client.StandardOutput.ReadToEndAsync();$stderr=$client.StandardError.ReadToEndAsync()
$record=@{pid=$client.Id;profile=$profile;source=$source;jarSha256=$hash;display=3;startedUtc=[DateTime]::UtcNow.ToString('O');exitCode=$null}
$record | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $repoPath ".tools/global-$Run/client-process.json") -Encoding utf8
Write-Output "STARTED native batch PID=$($client.Id), display3, $hash"
$client.WaitForExit()
$record.exitCode=$client.ExitCode;$record.finishedUtc=[DateTime]::UtcNow.ToString('O')
$record | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $repoPath ".tools/global-$Run/client-process.json") -Encoding utf8
[IO.File]::WriteAllText((Join-Path $repoPath ".tools/global-$Run/client-console.log"),$stdout.Result+$stderr.Result)
if($WalkOnly){
    $walkReview=Join-Path $profile 'validation/global-walk/review.json'
    if(-not(Test-Path -LiteralPath $walkReview) -or -not((Get-Content -LiteralPath $walkReview -Raw|ConvertFrom-Json).passed)){throw 'Native walk failed or incomplete; preserve client/server traces.'}
}
Write-Output "NATIVE EXIT=$($client.ExitCode)";exit $client.ExitCode
