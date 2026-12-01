# PGConnect — test plan (AGENTS.md §14)

## Backend

| Test | Type | Covers | Status |
|---|---|---|---|
| `LivenessWithoutMongoTest` | Unit (no Docker) | Process starts; liveness UP when Mongo down | PASS |
| `LivenessWithoutMongoTest.readinessIsDownWhenMongoIsDown` | Unit (no Docker) | Readiness DOWN when Mongo down | PASS |
| `ErrorModelTest` | Unit (no Docker) | Error envelope + trace id + OpenAPI | PASS |
| `ReadinessWithMongoIT` | Integration (Docker) | Readiness UP when Mongo up | SKIPPED locally (engine unavailable; runs in CI with `-Pintegration`) |
| `mvnw clean verify` | Build gate | Compile + unit tests | PASS |

## Android

| Test | Type | Covers | Status |
|---|---|---|---|
| `ContrastTest` (3 tests) | Unit JVM | 4.5:1 text / 3:1 icon pairs, role accents distinct | PASS |
| `lint` | Static | Lint rules | PASS |
| `ktlintCheck` | Format | ktlint rules | PASS |
| `detekt` | Static | Detekt rules (Compose naming, design‑system literals) | PASS |
| `assembleDevDebug` | Build | Debug APK | PASS |
| `assembleProdRelease` | Build | Release APK | PASS |
| `bundleProdRelease` | Build | Release AAB | PASS |
| Instrumented (connected) | Device | Smoke on real device | NOT RUN (no device attached locally) |
| TalkBack / font‑scale 1.3/2.0 | Manual a11y | a11y matrix | NOT RUN |
| `dumpsys gfxinfo` | Perf | Scroll jank | NOT RUN |

## Smoke (manual)

1. Install `app-dev-debug.apk` on emulator or device: `adb install -r app/build/outputs/apk/dev/debug/app-dev-debug.apk`.
2. Launch: `adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.MainActivity`.
3. Verify no FATAL/ANR in `adb logcat`.
4. Navigate to `server_status` (deep‑link or in‑app nav) and confirm readiness reports (backend must be running).
5. Open the debug gallery: `adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity`.

## CI gate

The CI workflow runs, in order:
1. Backend: `./mvnw -B -q clean verify` (unit) + `./mvnw -B -q clean verify -Pintegration` (docker IT).
2. Android: `./gradlew lint ktlintCheck detekt testDevDebugUnitTest assembleDevDebug assembleProdRelease bundleProdRelease`.
3. Docker: `docker compose up -d --build` smoke test with health probes.
