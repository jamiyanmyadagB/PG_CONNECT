# PGConnect reset: wipe DB volume and re-seed (asks for confirmation)
Set-Location (Split-Path -Parent $PSScriptRoot)
$ans = Read-Host "This will DELETE all data (docker compose down -v). Continue? (y/N)"
if ($ans -ne "y" -and $ans -ne "Y") { Write-Host "Aborted."; exit 0 }
docker compose down -v
& "$PSScriptRoot\start.ps1"
