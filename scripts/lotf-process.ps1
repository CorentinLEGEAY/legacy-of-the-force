function Invoke-LotfProcess {
    param([Parameter(Mandatory)][string]$Executable,
          [string[]]$Arguments=@(),
          [Parameter(Mandatory)][string]$WorkingDirectory,
          [Parameter(Mandatory)][string]$LogPath)
    if(Test-Path -LiteralPath $LogPath){throw "Preserve the previous process log: $LogPath"}
    $info=[Diagnostics.ProcessStartInfo]::new()
    $info.FileName=$Executable;$info.WorkingDirectory=$WorkingDirectory
    $info.UseShellExecute=$false;$info.CreateNoWindow=$true
    $info.RedirectStandardOutput=$true;$info.RedirectStandardError=$true
    foreach($argument in $Arguments){$info.ArgumentList.Add($argument)}
    $process=[Diagnostics.Process]::new();$process.StartInfo=$info
    try {
        $process.Start() | Out-Null
        $null=$process.Handle
        $started=$process.StartTime.ToUniversalTime().ToString('O')
        $stdout=$process.StandardOutput.ReadToEndAsync();$stderr=$process.StandardError.ReadToEndAsync()
        @{pid=$process.Id;executable=$Executable;startedUtc=$started;finishedUtc=$null;exitCode=$null} |
            ConvertTo-Json | Set-Content -LiteralPath "$LogPath.process.json"
        while(-not $process.WaitForExit(1000)){}
        ($stdout.GetAwaiter().GetResult()+$stderr.GetAwaiter().GetResult()) | Set-Content -LiteralPath $LogPath
        $result=[pscustomobject]@{pid=$process.Id;executable=$Executable;startedUtc=$started;finishedUtc=[DateTime]::UtcNow.ToString('O');exitCode=$process.ExitCode;log=$LogPath}
        $result | ConvertTo-Json | Set-Content -LiteralPath "$LogPath.process.json"
        return $result
    } finally {$process.Dispose()}
}
