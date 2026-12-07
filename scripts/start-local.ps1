# PGConnect local start WITHOUT Docker (Windows PowerShell)
# Requires: PostgreSQL 16 installed locally, Java 21, Maven wrapper.
# Setup once:
#   1. Install PostgreSQL 16 from https://www.postgresql.org/download/windows/
#   2. Create DB + user:
#        psql -U postgres -c "CREATE USER pgconnect WITH PASSWORD 'pgconnect';"
#        psql -U postgres -c "CREATE DATABASE pgconnect OWNER pgconnect;"
#   3. Ensure Postgres is running on localhost:5432.
$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

$env:SERVER_PORT = "8081"
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/pgconnect?TimeZone=UTC"
$env:SPRING_DATASOURCE_USERNAME = "pgconnect"
$env:SPRING_DATASOURCE_PASSWORD = "pgconnect"
$env:APP_PUBLIC_BASE_URL = "http://localhost:8081"
$env:AUTH_OTP_LOG_TO_CONSOLE = "true"
$env:JWT_HMAC_SECRET = "dev-only-not-a-secret-change-in-prod"
$env:JAVA_TOOL_OPTIONS = "-Xmx512m -Duser.timezone=UTC"

Write-Host "Starting backend on port 8081 (local Postgres)..." -ForegroundColor Yellow
& .\pgconnect-api-java\mvnw.cmd spring-boot:run
