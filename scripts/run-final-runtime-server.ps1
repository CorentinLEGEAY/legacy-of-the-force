param([ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run,
      [ValidatePattern('^[0-9a-f]{40}$')][string]$Source,
      [ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$RecoverFromRun,[switch]$PlanetVoyages,[switch]$AssetGallery,[switch]$LoadProfile,
      [switch]$GroupCut,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$GroupRecoverFromRun,
      [ValidateSet('assemble','exchange','awaken')][string]$WorkshopCut,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$WorkshopRecoverFromRun,
      [switch]$VehicleProfile,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$VehicleRecoverFromRun,
      [ValidateSet('base','duo','cargo')][string]$VehicleDesign='base',
      [switch]$SystemsProfile,[ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$SystemsRecoverFromRun)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'lotf-artifact.ps1')
if(-not $Run -or -not $Source){throw 'A fresh run identifier and exact source commit are required.'}
$groupScope=$GroupCut -or [bool]$GroupRecoverFromRun
$workshopScope=[bool]$WorkshopCut -or [bool]$WorkshopRecoverFromRun
$vehicleScope=$VehicleProfile -or [bool]$VehicleRecoverFromRun
$systemsScope=$SystemsProfile -or [bool]$SystemsRecoverFromRun
if($systemsScope -and ($GroupCut -or $GroupRecoverFromRun -or $RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or $workshopScope -or $vehicleScope -or ($SystemsProfile -and $SystemsRecoverFromRun))){throw 'Advanced systems validation requires its own exclusive scope.'}
if($vehicleScope -and ($GroupCut -or $GroupRecoverFromRun -or $RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or $workshopScope -or ($VehicleProfile -and $VehicleRecoverFromRun))){throw 'Vehicle validation requires its own exclusive scope.'}
if($workshopScope -and ($GroupCut -or $GroupRecoverFromRun -or $RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or ($WorkshopCut -and $WorkshopRecoverFromRun))){throw 'Workshop cut/recovery requires its own exclusive scope.'}
if($groupScope -and ($RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or ($GroupCut -and $GroupRecoverFromRun))){throw 'Group cut/recovery requires its own exclusive scope.'}
if($LoadProfile -and ($RecoverFromRun -or $PlanetVoyages -or $AssetGallery)){throw 'Load profiling requires its own fresh world and scope.'}
if($RecoverFromRun -and $PlanetVoyages){throw 'Read-only recovery and supplied travel are separate scopes.'}
if($AssetGallery -and ($RecoverFromRun -or $PlanetVoyages)){throw 'Native asset review requires its own fresh world and scope.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$runPath=Join-Path $repoPath "run-final-$Run"
if(Test-Path -LiteralPath $runPath){throw 'Fresh final world required; existing evidence is preserved.'}
New-Item -ItemType Directory -Path (Join-Path $runPath 'world/serverconfig') | Out-Null
$copyFrom=if($SystemsRecoverFromRun){$SystemsRecoverFromRun}elseif($VehicleRecoverFromRun){$VehicleRecoverFromRun}elseif($WorkshopRecoverFromRun){$WorkshopRecoverFromRun}elseif($GroupRecoverFromRun){$GroupRecoverFromRun}else{$RecoverFromRun}
if($copyFrom){
    $previous=Get-Content -LiteralPath (Join-Path $repoPath ".tools/final-$copyFrom-result.json") -Raw | ConvertFrom-Json
    if($SystemsRecoverFromRun -and (-not $previous.systemsProfile -or $previous.systemsRecoveryFromRun)){throw 'Systems recovery requires its completed original systems scope.'}
    if($VehicleRecoverFromRun -and (-not $previous.vehicleProfile -or $previous.vehicleRecoveryFromRun)){throw 'Vehicle recovery requires its completed original vehicle scope.'}
    $jarHash=(Get-FileHash -LiteralPath (Get-LotfArtifactPath -RepositoryRoot $repoPath) -Algorithm SHA256).Hash
    if(-not $previous.observed -or $previous.failure -or $previous.serverStillLive -or $previous.jarSha256 -ne $jarHash -or @($previous.clients | Where-Object {$_.forced -or $_.exitCode -ne 0}).Count){throw 'Recovery requires a fully observed stopped source run of this production artifact.'}
    if($GroupRecoverFromRun -or $WorkshopRecoverFromRun){
        $expectedCut=if($WorkshopRecoverFromRun){$previous.workshopCut -in @('assemble','exchange','awaken')}else{[bool]$previous.groupCut}
        if(-not $expectedCut -or -not $previous.nativeKill -or $previous.nativeKill.nativeExitCode -eq 0 -or $previous.serverExitCode -eq 0 -or $previous.nativeKill.run -ne $copyFrom){throw 'Recovery requires the matching owned abnormal process-cut manifest.'}
    }elseif($previous.serverExitCode -ne 0){throw 'Ordinary recovery requires a clean server shutdown.'}
    $sourceWorld=Join-Path $repoPath "run-final-$copyFrom/world"
    $checkpointName=if($WorkshopRecoverFromRun){'validation/final-workshop-cut.nbt'}else{'validation/final-group-cut.nbt'}
    if(($GroupRecoverFromRun -or $WorkshopRecoverFromRun) -and -not (Test-Path -LiteralPath (Join-Path $sourceWorld $checkpointName))){throw 'Owned cut checkpoint is missing.'}
    if((Get-Item -LiteralPath $sourceWorld).Attributes -band [IO.FileAttributes]::ReparsePoint){throw 'Recovery refuses a linked source world.'}
    if(Get-ChildItem -LiteralPath $sourceWorld -Recurse -Attributes ReparsePoint){throw 'Recovery refuses linked source entries.'}
    $sourceLock=[IO.File]::Open((Join-Path $sourceWorld 'session.lock'),[IO.FileMode]::Open,[IO.FileAccess]::ReadWrite,[IO.FileShare]::None)
    try {
        $files=@(Get-ChildItem -LiteralPath $sourceWorld -Recurse -File | Where-Object {$_.FullName -ne (Join-Path $sourceWorld 'session.lock')})
        $hashes=@($files | ForEach-Object {@{path=[IO.Path]::GetRelativePath($sourceWorld,$_.FullName);sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}})
        foreach($file in $files){
            if($file.Attributes -band [IO.FileAttributes]::ReparsePoint){throw 'Recovery refuses linked source files.'}
            $target=Join-Path (Join-Path $runPath 'world') ([IO.Path]::GetRelativePath($sourceWorld,$file.FullName))
            New-Item -ItemType Directory -Path (Split-Path -Parent $target) -Force | Out-Null
            Copy-Item -LiteralPath $file.FullName -Destination $target
        }
        @{sourceRun=$copyFrom;expectedAbnormalCut=([bool]$GroupRecoverFromRun -or [bool]$WorkshopRecoverFromRun);files=$hashes} | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $repoPath ".tools/final-$Run-recovery-source.json")
    } finally {$sourceLock.Dispose()}
}
@'
server-ip=127.0.0.1
server-port=25589
online-mode=false
enable-rcon=false
spawn-protection=0
level-name=world
level-seed=20261202
level-type=minecraft:flat
generator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}
generate-structures=false
gamemode=survival
difficulty=normal
max-players=2
view-distance=3
simulation-distance=3
'@ | Set-Content -LiteralPath (Join-Path $runPath 'server.properties') -Encoding ascii
if(-not $copyFrom){
@'
[plans]
maximumSavedPerPlayer=2
'@ | Set-Content -LiteralPath (Join-Path $runPath 'world/serverconfig/legacyoftheforce-speeder.toml') -Encoding ascii
@'
[rpg]
energyRegenPerSecond=0.0
'@ | Set-Content -LiteralPath (Join-Path $runPath 'world/serverconfig/legacyoftheforce-server.toml') -Encoding ascii
}
if($LoadProfile -or $GroupCut){
@'
[rpg]
maxEnergy=10000.0
energyRegenPerSecond=0.0
'@ | Set-Content -LiteralPath (Join-Path $runPath 'world/serverconfig/legacyoftheforce-server.toml') -Encoding ascii
}
if($SystemsProfile){
@'
[rpg]
maxEnergy=1000.0
energyRegenPerSecond=0.0
'@ | Set-Content -LiteralPath (Join-Path $runPath 'world/serverconfig/legacyoftheforce-server.toml') -Encoding ascii
}
$campaign=if($RecoverFromRun -or $PlanetVoyages -or $AssetGallery -or $LoadProfile -or $groupScope -or $workshopScope -or $vehicleScope -or $systemsScope){'false'}else{'true'}
$recovery=if($RecoverFromRun){'true'}else{'false'}
$voyages=if($PlanetVoyages){'true'}else{'false'}
$assets=if($AssetGallery){'true'}else{'false'}
$load=if($LoadProfile){'true'}else{'false'}
$groups=if($groupScope){'true'}else{'false'}
$workshop=if($workshopScope){'true'}else{'false'}
$vehicle=if($vehicleScope){'true'}else{'false'}
$systems=if($systemsScope){'true'}else{'false'}
$initPath=Join-Path $repoPath ".tools/final-$Run-server.init.gradle"
@"
gradle.projectsEvaluated {
    rootProject.neoForge.runs.named('server') {
        gameDirectory = rootProject.file('run-final-$Run')
        systemProperty 'lotf.validation.finalCampaign', '$campaign'
        systemProperty 'lotf.validation.finalRecovery', '$recovery'
        systemProperty 'lotf.validation.finalVoyages', '$voyages'
        systemProperty 'lotf.validation.finalAssets', '$assets'
        systemProperty 'lotf.validation.finalLoad', '$load'
        systemProperty 'lotf.validation.finalGroups', '$groups'
        systemProperty 'lotf.validation.finalWorkshop', '$workshop'
        systemProperty 'lotf.validation.finalVehicle', '$vehicle'
        systemProperty 'lotf.validation.vehicleDesign', '$VehicleDesign'
        systemProperty 'lotf.validation.finalSystems', '$systems'
        systemProperty 'lotf.validation.systemsRecoveryFrom', '$SystemsRecoverFromRun'
        systemProperty 'lotf.validation.vehicleRecoveryFrom', '$VehicleRecoverFromRun'
        systemProperty 'lotf.validation.workshopOperation', '$WorkshopCut'
        systemProperty 'lotf.validation.workshopRecoveryFrom', '$WorkshopRecoverFromRun'
        systemProperty 'lotf.validation.groupRecoveryFrom', '$GroupRecoverFromRun'
        systemProperty 'lotf.validation.recoveryFrom', '$RecoverFromRun'
        systemProperty 'lotf.validation.source', '$Source'
    }
}
"@ | Set-Content -LiteralPath $initPath -Encoding ascii
& (Join-Path $PSScriptRoot 'gradle.ps1') runServer --init-script $initPath --console=plain
exit $LASTEXITCODE
