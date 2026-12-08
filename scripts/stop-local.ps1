$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$pidFile = Join-Path $root '.runtime/processes.json'
if (-not (Test-Path -LiteralPath $pidFile)) { Write-Host 'No project process record found.'; exit 0 }
$items = @(Get-Content -Raw $pidFile | ConvertFrom-Json)
foreach ($item in $items) {
    $processInfo = Get-CimInstance Win32_Process -Filter "ProcessId = $($item.processId)" -ErrorAction SilentlyContinue
    if ($processInfo -and $processInfo.CommandLine -and $processInfo.CommandLine.Contains($root)) {
        Stop-Process -Id $item.processId -Force
        Write-Host "Stopped $($item.name) (PID $($item.processId))."
    }
}
Remove-Item -LiteralPath $pidFile -Force
Write-Host 'Project services stopped. MySQL, Redis, and Nacos were not stopped.'
