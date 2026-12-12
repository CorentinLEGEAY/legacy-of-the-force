param([ValidatePattern('^rg[a-z0-9]{1,10}$')][string]$Run='rg10',[ValidatePattern('^rg[a-z0-9]{1,10}$')][string]$TemplateRun,[switch]$WalkOnly)
$ErrorActionPreference='Stop'
$repoPath=[IO.Path]::GetFullPath((Split-Path $PSScriptRoot -Parent))
if($WalkOnly -and -not $TemplateRun){throw 'Walking requires a stopped review world with six recorded natural sites.'}
$sourcePath=if($TemplateRun){Join-Path $repoPath "run-global-$TemplateRun/world"}else{Join-Path $repoPath 'run-final-fg10s4-r/world'}
$runPath=[IO.Path]::GetFullPath((Join-Path $repoPath "run-global-$Run"))
if(-not $runPath.StartsWith($repoPath+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Review copy must stay within the repository'}
if(Test-Path -LiteralPath $runPath){throw 'Preserve the existing review world; choose a fresh run'}
if(-not(Test-Path -LiteralPath $sourcePath)){throw 'The advanced source world is required'}
if($WalkOnly){foreach($planet in @('ilum','tatooine','endor','mustafar','dagobah','jedha')){if(-not(Test-Path -LiteralPath (Join-Path $sourcePath "validation/global-generation/$planet.json"))){throw "Saved natural site proof missing: $planet"}}}
$recordPath=Join-Path $repoPath ".tools/global-$Run"
if(Test-Path -LiteralPath $recordPath){throw 'Preserve the existing review evidence'}
New-Item -ItemType Directory -Path $recordPath | Out-Null
$lock=[IO.File]::Open((Join-Path $sourcePath 'session.lock'),[IO.FileMode]::Open,[IO.FileAccess]::ReadWrite,[IO.FileShare]::None)
try{
    $files=@{}
    foreach($file in Get-ChildItem -LiteralPath $sourcePath -Recurse -File){
        $relative=[IO.Path]::GetRelativePath($sourcePath,$file.FullName)
        if($relative -eq 'session.lock'){continue}
        $files[$relative.Replace('\','/')]=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash
        $destination=Join-Path (Join-Path $runPath 'world') $relative
        New-Item -ItemType Directory -Force -Path (Split-Path $destination -Parent) | Out-Null
        Copy-Item -LiteralPath $file.FullName -Destination $destination
        if((Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash -ne $files[$relative.Replace('\','/')]){throw 'World copy hash mismatch'}
    }
    @{source=$sourcePath;copy=(Join-Path $runPath 'world');lockedSnapshot=$true;files=$files} | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath (Join-Path $recordPath 'source-world.json') -Encoding utf8
}finally{$lock.Dispose()}
@'
server-ip=127.0.0.1
server-port=25589
online-mode=false
enable-rcon=false
spawn-protection=0
level-name=world
difficulty=normal
view-distance=6
simulation-distance=4
max-tick-time=120000
'@ | Set-Content -LiteralPath (Join-Path $runPath 'server.properties') -Encoding ascii
Copy-Item -LiteralPath (Join-Path $repoPath 'run-design-web01/eula.txt') -Destination (Join-Path $runPath 'eula.txt')
Copy-Item -LiteralPath (Join-Path $repoPath 'run-design-web01/ops.json') -Destination (Join-Path $runPath 'ops.json')
$artFlag=(-not $WalkOnly).ToString().ToLowerInvariant();$walkFlag=$WalkOnly.ToString().ToLowerInvariant()
"allprojects { afterEvaluate { neoForge.runs.server { gameDirectory = rootProject.file('run-global-$Run'); systemProperty 'lotf.validation.globalArt', '$artFlag'; systemProperty 'lotf.validation.globalWalk', '$walkFlag' } } }" | Set-Content -LiteralPath (Join-Path $recordPath 'server.init.gradle') -Encoding ascii
Write-Output "PREPARED $runPath with $($files.Count) exact source files; isolated art fixtures only"
