#!/usr/bin/env bash
# Disk report: repo size, build outputs, Docker usage, free space.
set -uo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT" || exit 1

echo "=== repository ==="
du -sh . 2>/dev/null
du -sh pgconnect-api pgconnect-api-java pgconnect-android docs 2>/dev/null

echo
echo "=== build outputs ==="
du -sh pgconnect-android/app/build 2>/dev/null
du -sh pgconnect-api-java/target 2>/dev/null
echo "tracked files over 1 MB:"
git ls-files -z | xargs -0 -I{} sh -c 'test -f "{}" && s=$(stat -c%s "{}") && [ "$s" -gt 1048576 ] && echo "  {} $((s/1024/1024)) MB"' 2>/dev/null || true

echo
echo "=== free space ==="
df -h . 2>/dev/null | tail -1

echo
echo "=== docker ==="
if docker info >/dev/null 2>&1; then
    docker system df
else
    echo "docker daemon unavailable"
fi
