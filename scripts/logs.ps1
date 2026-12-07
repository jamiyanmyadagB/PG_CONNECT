# Tail backend logs
Set-Location (Split-Path -Parent $PSScriptRoot)
docker compose logs -f backend
