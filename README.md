# PGConnect (PG-Hub)

Paying-guest (hostel/PG) accommodation management platform connecting **Residents**, **Caretakers**, and **Owners** for complaints, rooms, payments, notices, and AI-assisted features.

- `pgconnect-api-java` — Spring Boot 4 API (Java 21, PostgreSQL 16, JPA/Hibernate, JWT, Actuator, OpenAPI)
- `pgconnect-android` — Jetpack Compose Android app (Kotlin 2.2.10, AGP 9.1.1, Hilt, Room, Retrofit)
- `pgconnect-api` — legacy Node/Express helper (optional; not required for the Java backend)

## Tech Stack

| Layer | Tech |
|---|---|
| Backend | Spring Boot 4, Java 21, PostgreSQL 16, JPA/Hibernate, JWT, Actuator |
| Android | Kotlin 2.2.10, Compose, Hilt, Room, Retrofit + OkHttp, kotlinx-serialization |
| Infra | Docker Compose (Postgres 16), Maven wrapper, Gradle wrapper |
| AI | Rule-based fallback (LLM optional via local env key) |

## Prerequisites

- JDK 21
- Android Studio + Android SDK (emulator recommended)
- Docker Desktop (for Postgres) **or** PostgreSQL 16 installed locally
- Maven wrapper (included) and Gradle wrapper (included)

## Environment Variables

Copy the template and fill in locally (never commit real values):

```bash
cp .env.example .env
```

Key variables (backend, `pgconnect-api-java`):

| Variable | Default | Notes |
|---|---|---|
| `SERVER_PORT` | `8081` | Backend port |
| `SPRING_PROFILES_ACTIVE` | `dev` | Use `dev` for local |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/pgconnect` | Postgres URL |
| `SPRING_DATASOURCE_USERNAME` | `pgconnect` | DB user |
| `SPRING_DATASOURCE_PASSWORD` | `pgconnect` | DB password |
| `JWT_HMAC_SECRET` | `dev-only-...` | Change in production |
| `GEMINI_API_KEY` / `OPENROUTER_API_KEY` | empty | Optional free LLM keys; leave empty for rule-based fallback |
| `AI_PROVIDER` | `auto` | `auto`, `gemini`, or `openrouter` |
| `AI_MODEL` | empty | Optional model override |

Android dev flavor uses base URL `http://10.0.2.2:8081/api/v1` (emulator → host). For a real device use `adb reverse tcp:8081 tcp:8081`.

Optional AI keys stay strictly local in `.env` (ignored by git). The backend reads them from the environment; never commit them.

## Step-by-Step Startup

### 1. PostgreSQL (Docker)

```bash
docker compose up -d postgres
```

Or use the local Postgres path via `scripts/start-local.ps1` (Windows, no Docker).

### 2. Backend (port 8081)

Docker one-command (Postgres + backend + seed + health wait):

```bash
# Windows
.\scripts\start.ps1
# macOS / Linux
./scripts/start.sh
```

Local Postgres (Windows, no Docker):

```powershell
.\scripts\start-local.ps1
```

Manual:

```bash
cd pgconnect-api-java
./mvnw -B clean compile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
curl http://localhost:8081/actuator/health/liveness
```

### 3. Seed demo data

```bash
bash scripts/seed.sh
```

Creates 4 demo accounts, 6 rooms/12 beds, 8 complaints, 3 months payments, 4 notices. (`scripts/seed.sh` uses LF line endings.)

### 4. Android app

```bash
cd pgconnect-android
./gradlew assembleDevDebug
```

Install the APK on an emulator. Emulator reaches the host backend at `http://10.0.2.2:8081`.

## Demo Credentials

| Role | Code | Name |
|---|---|---|
| Owner | `OWN1001` | Rajesh Sharma |
| Caretaker | `CTK2001` | Suresh Verma |
| Resident | `PG12345` | Aarav Mehta (Room 204, Bed A) |
| Resident | `PG12346` | Priya Nair (Room 102, Bed B) |

## Architecture

```mermaid
flowchart LR
  A[Android App<br/>Compose + Hilt] -->|REST /api/v1| B[Spring Boot API<br/>Java 21]
  B --> C[(PostgreSQL)]
  B --> D[AI Service<br/>rule-based fallback]
```

## Features by Role

- **Resident**: submit/view complaints, room & bed status, payments, notices, check-in
- **Caretaker**: dashboard metrics, complaint priorities, AI categorization
- **Owner**: create PG, manage notices, view all complaints, emergency contacts, AI insights

## API Surface (selected)

| Method | Endpoint | Description |
|---|---|---|
| POST | /auth/login-with-code | Login with demo codes |
| GET | /pgs/{id}/rooms | List rooms |
| GET/POST | /complaints | List/submit complaints |
| POST | /ai/categorize | Categorize complaint |
| GET | /ai/priorities | Caretaker daily priorities |
| GET | /ai/insights | Owner AI insights |
| POST | /ai/chat | Role-aware AI chat |
| GET | /notices | List notices |

## Tests

```bash
# Backend
cd pgconnect-api-java && ./mvnw -B clean test
# Android
cd pgconnect-android && ./gradlew testDevDebugUnitTest
```

## Troubleshooting

- **CRLF line endings**: Shell scripts must use LF. If you see `^M` errors, convert: `sed -i 's/\r$//' scripts/*.sh`.
- **Emulator cannot reach backend**: ensure backend is on port 8081 and use `http://10.0.2.2:8081`. For a real device run `adb reverse tcp:8081 tcp:8081`.
- **Postgres connection refused**: confirm Docker Postgres is up (`docker compose ps`) or local Postgres on port 5432.
- **Secrets**: keep `.env` local; only `.env.example` is committed.

## Known Limitations

- No LLM API key configured by default — rule-based fallback only
- Release build (R8 minification) not verified
- Physical device `adb reverse` not tested
- Some S2–S7 AI features not yet coded
