#!/usr/bin/env bash
# Seed a local development database with sample data.
# Phase 0: no domain data yet; this is a stub so the script exists and is executable.
# Future phases: call the API's seed endpoint (POST /api/v1/admin/seed) with a dev token.
set -uo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT" || exit 1

BASE_URL="${BASE_URL:-http://localhost:8080}"

if ! curl -fsS "$BASE_URL/actuator/health/liveness" >/dev/null 2>&1; then
    echo "API not reachable at $BASE_URL. Start it first: docker compose up -d"
    exit 1
fi

echo "No seed data defined yet (Phase 0 skeleton)."
echo "Once domain endpoints exist, this script will POST sample PGs, residents and bills."
exit 0
