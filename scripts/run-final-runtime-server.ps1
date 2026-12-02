param([ValidatePattern('^[a-z0-9_-]{1,12}$')][string]$Run,
      [ValidatePattern('^[0-9a-f]{40}$')][string]$Source)
$ErrorActionPreference='Stop'
if(-not $Run -or -not $Source){throw 'A fresh run identifier and exact source commit are required.'}
$repoPath=[IO.Path]::GetFullPath((Split-Path -Parent $PSScriptRoot))
$runPath=Join-Path $repoPath "run-final-$Run"
if(Test-Path -LiteralPath $runPath){throw 'Fresh final world required; existing evidence is preserved.'}
New-Item -ItemType Directory -Path (Join-Path $runPath 'world/serverconfig') | Out-Null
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
@'
[plans]
maximumSavedPerPlayer=2
'@ | Set-Content -LiteralPath (Join-Path $runPath 'world/serverconfig/legacyoftheforce-speeder.toml') -Encoding ascii
@'
[rpg]
energyRegenPerSecond=0.0
'@ | Set-Content -LiteralPath (Join-Path $runPath 'world/serverconfig/legacyoftheforce-server.toml') -Encoding ascii
$initPath=Join-Path $repoPath ".tools/final-$Run-server.init.gradle"
@"
gradle.projectsEvaluated {
    rootProject.neoForge.runs.named('server') {
        gameDirectory = rootProject.file('run-final-$Run')
        systemProperty 'lotf.validation.finalCampaign', 'true'
        systemProperty 'lotf.validation.source', '$Source'
    }
}
"@ | Set-Content -LiteralPath $initPath -Encoding ascii
& (Join-Path $PSScriptRoot 'gradle.ps1') runServer --init-script $initPath --console=plain
exit $LASTEXITCODE
