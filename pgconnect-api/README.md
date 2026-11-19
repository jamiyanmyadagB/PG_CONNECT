# PGConnect API — Phases 1–2

**Backend choice:** Express was selected for its small, straightforward middleware model and broad Node.js ecosystem, which keeps the API easy to extend and test.

## Run locally (PowerShell)

Requirements: Node.js 20+ and MongoDB for database-backed endpoints. The HTTP server starts even while MongoDB is unavailable so health checks remain available.

```powershell
Copy-Item .env.example .env
npm.cmd ci
npm.cmd run dev
```

The API listens on `http://localhost:4000` by default. `GET /health` is a liveness endpoint and returns HTTP 200 with `{"status":"degraded","db":"disconnected"}` while MongoDB is down. `GET /ready` returns HTTP 503 until the database is connected; it returns HTTP 200 once ready. The server retries MongoDB connections with backoff and handles SIGINT/SIGTERM gracefully.

Set `CORS_ORIGIN` to a comma-separated list of exact HTTP(S) frontend origins, without URL paths. The sample allows the two local development origins; production rejects wildcard CORS.

IP limits and per-account OTP limits are currently stored in process memory. Per-account OTP requests are capped at five per 15 minutes, in addition to the IP limit. This is an abstractable store interface, but limits reset on restart and are not shared across multiple API instances; use a shared store such as Redis before horizontal scaling.

For local OTP testing, use `OTP_DELIVERY_MODE=console` and read the code printed by the API process. Console delivery is development-only. **No production email/SMS provider is configured yet.** Before production auth, configure a real delivery adapter and replace all sample JWT/OTP secrets with unique values.

## Authentication endpoints

- `POST /auth/register` — create a resident account and request a registration verification code.
- `POST /auth/login` — request a login code for an existing verified email/phone.
- `POST /auth/otp/verify` — verify the six-digit code; returns access and refresh JWTs.
- `POST /auth/refresh` — rotate a refresh JWT; the old refresh token is invalidated.
- `POST /auth/logout` — revoke a refresh session (idempotent).
- `GET /auth/me` — current verified user; requires `Authorization: Bearer <accessToken>`.

Registration and login-code request responses do not disclose whether a contact is registered. Phone identifiers must use E.164 format, such as `+14155552671`. Public registration always assigns the `resident` role; caretaker and owner accounts cannot be created by changing a request field.

Run endpoint and auth tests with `npm.cmd test`. Integration tests use `mongodb-memory-server` and Supertest.

## Current phases

Phase 1 establishes the Express app, environment configuration, Mongoose connection, graceful shutdown, and health/readiness endpoints. Phase 2 adds user, OTP challenge, and refresh session schemas; OTP-based authentication; JWT rotation/revocation; and active-account/RBAC middleware. Domain CRUD and privileged role provisioning are subsequent phases.
