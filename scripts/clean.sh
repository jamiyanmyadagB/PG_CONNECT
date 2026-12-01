#!/usr/bin/env bash
# Clean build outputs. Never touches sources or tracked files.
set -uo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT" || exit 1

echo "removing Android build outputs"
rm -rf pgconnect-android/app/build pgconnect-android/build

echo "removing Maven target"
rm -rf pgconnect-api-java/target

if [ "${1:-}" = "--with-docker" ]; then
    echo "stopping compose stack and removing volumes"
    docker compose down -v
fi

echo "done. free space:"
df -h . | tail -1
