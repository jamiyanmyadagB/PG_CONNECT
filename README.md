# PGConnect

Paying‑guest accommodation management app — Android client + Spring Boot API.

## Repository layout

- `pgconnect-android/` — Android app (Compose, Material 3, Hilt, Room, Retrofit).
- `pgconnect-api-java/` — Spring Boot 4.2 API (actuator health, OpenAPI, Mongo).
- `pgconnect-api/` — legacy Node/Express service (kept untouched in this phase).
- `docs/` — progress, versions, test plan, API, ERD, screenshots.
- `scripts/` — QA gates, seed, disk report, clean.
- `docker-compose.yml` — API + Mongo (single‑node replica set).

## Prerequisites

- JDK 21 (Temurin recommended)
- Maven 3.9+
- Android SDK (platforms 34/35/36.1/37.0)
- Docker (for the compose stack)
- Gradle wrapper (bundled)

## Run the backend

```bash
cd pgconnect-api-java
./mvnw -B -Dmaven.repo.local=D:/m2 clean verify   # unit + context tests
docker compose -f ../docker-compose.yml up -d --build
curl http://localhost:8080/actuator/health/liveness
curl http://localhost:8080/actuator/health/readiness
```

## Build the Android app

```bash
cd pgconnect-android
./gradlew lint ktlintCheck detekt testDevDebugUnitTest assembleDevDebug
```

Output: `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.

## How to see the app

### Emulator (10.0.2.2)

1. Start an emulator (API 26+).
2. `adb install -r pgconnect-android/app/build/outputs/apk/dev/debug/app-dev-debug.apk`
3. `adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.MainActivity`
4. The dev flavor talks to `http://10.0.2.2:8080/api/v1` (your host loopback).

### Real phone (adb reverse)

1. Connect the phone via USB, enable USB debugging.
2. `adb reverse tcp:8080 tcp:8080`
3. `adb install -r app-dev-debug.apk`
4. The dev flavor's `10.0.2.2` will not resolve on a real phone — rebuild with a phone‑reachable base URL, or use the CI‑built APK.

### CI‑built APK

GitHub Actions builds `app-dev-debug.apk` on every PR and publishes it as a workflow artifact. Download it from the Actions tab, then `adb install -r` it.

### Debug gallery (design system)

```bash
adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity
# variants:
adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity --es role OWNER
adb shell am start -n com.pgconnect.app.dev/com.pgconnect.app.debug.DesignGalleryActivity --ez reduced true
```

### Server status screen

Navigate to the `server_status` route in the app (debug builds only) to probe backend readiness.
EOF