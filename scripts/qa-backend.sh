#!/usr/bin/env bash
# Backend QA gate (AGENTS.md section 14). Run from the repo root.
# Extra Maven flags (for example a local repository on another drive):
#   MAVEN_ARGS_EXTRA="-Dmaven.repo.local=D:/m2" scripts/qa-backend.sh
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
API="$ROOT/pgconnect-api-java"
FAILED=0
NOTES=()
EXTRA="${MAVEN_ARGS_EXTRA:-}"
BASE_URL="http://localhost:${SERVER_PORT:-8080}"

step() {
    local name="$1"
    shift
    echo
    echo "==================== $name ===================="
    if "$@"; then
        echo "PASS: $name"
    else
        echo "FAIL: $name"
        FAILED=1
    fi
}

cd "$API" || exit 1

step "mvnw clean verify" ./mvnw -q -B $EXTRA clean verify

echo
echo "==================== docker compose ===================="
if docker info >/dev/null 2>&1; then
    if docker compose -f "$ROOT/docker-compose.yml" up -d --build; then
        echo "PASS: compose up"
        # Wait for the API health endpoint.
        for _ in $(seq 1 30); do
            if curl -fsS "$BASE_URL/actuator/health/liveness" >/dev/null 2>&1; then break; fi
            sleep 3
        done
        echo "--- liveness ---"
        curl -sS "$BASE_URL/actuator/health/liveness" || { echo "FAIL: liveness"; FAILED=1; }
        echo
        echo "--- readiness ---"
        curl -sS "$BASE_URL/actuator/health/readiness" || { echo "FAIL: readiness"; FAILED=1; }
        echo
        echo "--- openapi ---"
        curl -fsS "$BASE_URL/v3/api-docs" >/dev/null && echo "PASS: /v3/api-docs" || { echo "FAIL: openapi"; FAILED=1; }
        echo "--- error model (404) ---"
        curl -sS "$BASE_URL/api/v1/does-not-exist"
        echo
    else
        echo "FAIL: compose up"
        FAILED=1
    fi
else
    echo "NOT RUN: docker daemon unavailable"
    NOTES+=("docker compose stack: NOT RUN (no docker daemon)")
fi

echo
echo "==================== shutdown ===================="
docker compose -f "$ROOT/docker-compose.yml" down -v >/dev/null 2>&1 && echo "compose down: ok"

echo
if [ "$FAILED" -eq 0 ]; then
    echo "BACKEND GATE RESULT: PASS"
    [ ${#NOTES[@]} -gt 0 ] && printf 'NOT TESTED: %s\n' "${NOTES[@]}"
    exit 0
fi
echo "BACKEND GATE RESULT: FAIL"
[ ${#NOTES[@]} -gt 0 ] && printf 'NOT TESTED: %s\n' "${NOTES[@]}"
exit 1
