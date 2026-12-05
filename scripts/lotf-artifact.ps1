function Get-LotfArtifactIdentity {
    param([string]$RepositoryRoot=(Split-Path -Parent $PSScriptRoot))
    $values=@{}
    foreach($line in Get-Content -LiteralPath (Join-Path $RepositoryRoot 'gradle.properties')){
        $match=[regex]::Match($line,'^\s*(mod_id|mod_version)\s*=\s*(.*?)\s*$')
        if(-not $match.Success){continue}
        $key=$match.Groups[1].Value
        if($values.ContainsKey($key)){throw "Duplicate artifact property: $key"}
        $values[$key]=$match.Groups[2].Value
    }
    if($values.mod_id -cnotmatch '^[a-z][a-z0-9_]{1,63}$' -or $values.mod_version -cnotmatch '^[0-9][A-Za-z0-9._+-]{0,63}$'){
        throw 'Missing or unsafe mod_id/mod_version in gradle.properties.'
    }
    [pscustomobject]@{ModId=$values.mod_id;Version=$values.mod_version;FileName="$($values.mod_id)-$($values.mod_version).jar"}
}

function Get-LotfArtifactPath {
    param([string]$RepositoryRoot=(Split-Path -Parent $PSScriptRoot),[string]$BuildDirectory='build')
    $identity=Get-LotfArtifactIdentity -RepositoryRoot $RepositoryRoot
    $artifactBuildPath=if([IO.Path]::IsPathRooted($BuildDirectory)){$BuildDirectory}else{Join-Path $RepositoryRoot $BuildDirectory}
    [IO.Path]::GetFullPath((Join-Path (Join-Path $artifactBuildPath 'libs') $identity.FileName))
}

function Assert-LotfJarIdentity {
    param([string]$Path,[string]$ModId,[string]$ExpectedVersion)
    if((Get-Item -LiteralPath $Path).Attributes -band [IO.FileAttributes]::ReparsePoint){throw 'A mod artifact cannot be a linked file.'}
    $package=[IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $entry=$package.GetEntry('META-INF/neoforge.mods.toml')
        if(-not $entry -or $entry.Length -gt 65536){throw 'Missing or oversized NeoForge mod metadata.'}
        $reader=[IO.StreamReader]::new($entry.Open())
        try {$metadata=$reader.ReadToEnd()} finally {$reader.Dispose()}
        $sections=[regex]::Matches($metadata,'(?ms)^[ \t]*\[\[mods\]\][ \t]*\r?\n(.*?)(?=^[ \t]*\[|\z)')
        if($sections.Count -ne 1){throw 'The packaged test accepts only the single Legacy of the Force mod.'}
        $id=[regex]::Match($sections[0].Groups[1].Value,'(?m)^[ \t]*modId[ \t]*=[ \t]*"([^"]+)"[ \t]*\r?$')
        $version=[regex]::Match($sections[0].Groups[1].Value,'(?m)^[ \t]*version[ \t]*=[ \t]*"([^"]+)"[ \t]*\r?$')
        if(-not $id.Success -or $id.Groups[1].Value -cne $ModId -or -not $version.Success){throw 'The artifact does not identify the expected mod.'}
        if($ExpectedVersion -and $version.Groups[1].Value -cne $ExpectedVersion){throw 'The artifact metadata differs from gradle.properties; build the current version.'}
    } finally {$package.Dispose()}
}

function Install-LotfPackagedArtifact {
    param([string]$RepositoryRoot,[string]$SourceJar,[string]$ModsDirectory)
    $identity=Get-LotfArtifactIdentity -RepositoryRoot $RepositoryRoot
    Assert-LotfJarIdentity -Path $SourceJar -ModId $identity.ModId -ExpectedVersion $identity.Version
    New-Item -ItemType Directory -Path $ModsDirectory -Force | Out-Null
    if((Get-Item -LiteralPath $ModsDirectory).Attributes -band [IO.FileAttributes]::ReparsePoint){throw 'The isolated mods directory cannot be linked.'}
    $modsRoot=[IO.Path]::GetFullPath($ModsDirectory)+[IO.Path]::DirectorySeparatorChar
    $sourceHash=(Get-FileHash -LiteralPath $SourceJar -Algorithm SHA256).Hash
    $installed=Join-Path $ModsDirectory $identity.FileName
    $plan=[Collections.Generic.List[object]]::new()
    foreach($existing in Get-ChildItem -LiteralPath $ModsDirectory -Filter '*.jar' -File){
        Assert-LotfJarIdentity -Path $existing.FullName -ModId $identity.ModId
        $oldHash=(Get-FileHash -LiteralPath $existing.FullName -Algorithm SHA256).Hash
        if($existing.Name -ceq $identity.FileName -and $oldHash -eq $sourceHash){continue}
        $archive=Join-Path $RepositoryRoot ".tools/candidates/$oldHash.jar"
        if(-not (Test-Path -LiteralPath $archive) -or (Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash -ne $oldHash){throw 'An unarchived installed artifact is preserved; do not overwrite or disable it.'}
        $disabled=[IO.Path]::GetFullPath($existing.FullName+'.disabled-'+$oldHash.Substring(0,12))
        if(-not $existing.FullName.StartsWith($modsRoot,[StringComparison]::OrdinalIgnoreCase) -or -not $disabled.StartsWith($modsRoot,[StringComparison]::OrdinalIgnoreCase)){throw 'Artifact move must stay in the isolated mods directory.'}
        if(Test-Path -LiteralPath $disabled){throw 'Preserve the existing disabled artifact; choose a fresh isolated installation.'}
        $plan.Add([pscustomobject]@{source=$existing.FullName;disabled=$disabled;sha256=$oldHash;archive=$archive})
    }
    # Validate every installed file before mutating this isolated directory.
    foreach($step in $plan){Move-Item -LiteralPath $step.source -Destination $step.disabled}
    Copy-Item -LiteralPath $SourceJar -Destination $installed -Force
    if((Get-FileHash -LiteralPath $installed -Algorithm SHA256).Hash -ne $sourceHash){throw 'Installed mod bytes differ from the selected artifact.'}
    [pscustomobject]@{path=$installed;sha256=$sourceHash;disabledPriorArtifacts=$plan.ToArray()}
}
