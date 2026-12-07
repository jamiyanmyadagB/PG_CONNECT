# PGConnect one-command start (Windows PowerShell)
$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

# 1. Check Docker
try { docker info *> $null } catch {
    Write-Host "ERROR: Docker is not running. Start Docker Desktop first." -ForegroundColor Red
    exit 1
}
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Docker is not running. Start Docker Desktop first." -ForegroundColor Red
    exit 1
}

# 2. Port conflict check
foreach ($port in 8081, 5432) {
    $inUse = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    if ($inUse) {
        Write-Host "ERROR: Port $port is already in use. Stop the conflicting process or change SERVER_PORT in .env." -ForegroundColor Red
        exit 1
    }
}

# 3. Start stack
Write-Host "Starting PGConnect (db + backend)..." -ForegroundColor Yellow
docker compose up -d --build --remove-orphans
if ($LASTEXITCODE -ne 0) { Write-Host "docker compose up failed." -ForegroundColor Red; exit 1 }

# 4. Wait for backend health
$baseUrl = "http://localhost:8081"
Write-Host "Waiting for backend..." -ForegroundColor Yellow
$ready = $false
for ($i = 0; $i -lt 60; $i++) {
    try {
        $r = Invoke-WebRequest -Uri "$baseUrl/actuator/health/liveness" -UseBasicParsing -TimeoutSec 3 -ErrorAction Stop
        if ($r.StatusCode -eq 200) { $ready = $true; break }
    } catch { }
    Start-Sleep -Seconds 2
}
if (-not $ready) {
    Write-Host "ERROR: Backend did not become healthy. Check: docker compose logs backend" -ForegroundColor Red
    exit 1
}
Write-Host "Backend healthy." -ForegroundColor Green

# 5. Seed if DB empty (check users count via db container)
$users = 0
try {
    $out = docker compose exec -T db psql -U pgconnect -d pgconnect -tAc "SELECT count(*) FROM users;" 2>$null
    $users = [int]($out.Trim())
} catch { $users = 0 }
if ($users -eq 0) {
    Write-Host "Seeding demo data..." -ForegroundColor Yellow
    docker compose --profile seed run --rm seed
    Write-Host "Seed done." -ForegroundColor Green
} else {
    Write-Host "DB already has data ($users users). Skipping seed." -ForegroundColor Green
}

Write-Host ""
Write-Host "Backend ready at http://localhost:8081, emulator URL http://10.0.2.2:8081. Now press Run in Android Studio." -ForegroundColor Green
