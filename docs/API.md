# PGConnect — API (Phase 0)

Base path: `/api/v1` (reserved; no domain endpoints yet).  
OpenAPI: `/v3/api-docs` (dev only).  
Swagger UI: `/swagger-ui.html` (dev only).

## Health (public, always available)

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/actuator/health/liveness` | Liveness probe — process alive. Always UP if the JVM is up. |
| `GET` | `/actuator/health/readiness` | Readiness probe — depends on MongoDB. Returns 503 when Mongo is down. |
| `GET` | `/v3/api-docs` | OpenAPI document (dev). |

## Error model

Every error body:

```json
{
  "error": {
    "code": "NOT_FOUND",
    "message": "Resource not found",
    "details": [],
    "traceId": "uuid"
  }
}
```

- `X-Trace-Id` response header carries the same id.
- Validation failures use code `VALIDATION_FAILED` with field‑level details.
- Unexpected errors use code `INTERNAL_ERROR` (no stack trace, no tenant ids).

## Configuration

- `MONGODB_URI` (env) — Mongo connection string (replica‑set aware).
- `SERVER_PORT` (env) — HTTP port (default 8080).
- `APP_PUBLIC_BASE_URL` (env) — public base URL used in OpenAPI `servers[]`.
- `SPRING_PROFILES_ACTIVE` — `dev` (default) or `prod`.

## Android client

- Dev flavor: `BuildConfig.API_ORIGIN = http://10.0.2.2:8080` (emulator loopback). Use `adb reverse tcp:8080 tcp:8080` for a real phone.
- Prod flavor: `BuildConfig.API_ORIGIN = https://api.pgconnect.example`.
- Readiness probe (debug screen): `GET ${API_ORIGIN}/actuator/health/readiness`.
- Debug builds allow cleartext to `10.0.2.2`, `localhost`, `127.0.0.1` only.
