#!/usr/bin/env bash
# Android QA gate (AGENTS.md section 14). Run from the repo root.
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP="$ROOT/pgconnect-android"
FAILED=0
NOTES=()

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

cd "$APP" || exit 1

step "clean" ./gradlew clean --console=plain -q || true
step "lint + ktlint + detekt" ./gradlew lint ktlintCheck detekt --console=plain
step "unit tests (devDebug)" ./gradlew testDevDebugUnitTest --console=plain
step "assemble devDebug + prodRelease + bundleProdRelease" \
    ./gradlew assembleDevDebug assembleProdRelease bundleProdRelease --console=plain

echo
echo "==================== instrumented tests ===================="
if command -v adb >/dev/null 2>&1 && [ -n "$(adb devices | awk 'NR>1 && $2=="device" {print $1}')" ]; then
    step "connectedDevDebugAndroidTest" ./gradlew connectedDevDebugAndroidTest --console=plain
else
    echo "NOT RUN: no adb device/emulator attached"
    NOTES+=("instrumented tests: NOT RUN (no device)")
fi

echo
echo "==================== device smoke (optional) ===================="
if command -v adb >/dev/null 2>&1 && [ -n "$(adb devices | awk 'NR>1 && $2=="device" {print $1}')" ]; then
    APK="$APP/app/build/outputs/apk/dev/debug/app-dev-debug.apk"
    adb install -r "$APK" >/dev/null 2>&1 && echo "installed $APK"
    adb shell am force-stop com.pgconnect.app.dev >/dev/null 2>&1
    adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.MainActivity >/dev/null 2>&1
    sleep 5
    FATAL=$(adb logcat -d 2>/dev/null | grep -E "FATAL|ANR" | grep -i pgconnect || true)
    if [ -n "$FATAL" ]; then
        echo "FAIL: crash/ANR in logcat"
        echo "$FATAL"
        FAILED=1
    else
        echo "PASS: no FATAL/ANR for com.pgconnect.app*"
    fi
else
    echo "NOT RUN: no device for install/smoke"
    NOTES+=("device smoke: NOT RUN (no device)")
fi

echo
if [ "$FAILED" -eq 0 ]; then
    echo "ANDROID GATE RESULT: PASS"
    [ ${#NOTES[@]} -gt 0 ] && printf 'NOT TESTED: %s\n' "${NOTES[@]}"
    exit 0
fi
echo "ANDROID GATE RESULT: FAIL"
[ ${#NOTES[@]} -gt 0 ] && printf 'NOT TESTED: %s\n' "${NOTES[@]}"
exit 1
