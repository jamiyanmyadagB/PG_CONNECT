# PGConnect API — Phases 1–2

**Backend choice:** Express was selected for its small, straightforward middleware model and broad Node.js ecosystem, which keeps the API easy to extend and test.

## Run locally

Requirements: Node.js 20+ and MongoDB running locally.

```bash
cp .env.example .env
npm install
npm run dev
```

The API listens on `http://localhost:4000` by default. `GET /` is a basic liveness response. `GET /health` reports process health and MongoDB readiness; it returns HTTP 503 while MongoDB is disconnected.

For local OTP testing, call the auth endpoints below and read the code printed by the API process. Console delivery is development-only. **Do not use the sample JWT/OTP secrets in production**; replace them with unique secret values and configure a real email/SMS delivery integration before enabling production auth.

## Authentication endpoints

- `POST /auth/register` — create a resident account and request a registration verification code.
- `POST /auth/login` — request a login code for an existing verified email/phone.
- `POST /auth/otp/verify` — verify the six-digit code; returns access and refresh JWTs.
- `POST /auth/refresh` — rotate a refresh JWT; the old refresh token is invalidated.
- `POST /auth/logout` — revoke a refresh session (idempotent).
- `GET /auth/me` — current verified user; requires `Authorization: Bearer <accessToken>`.

Phone identifiers must use E.164 format, such as `+14155552671`. Public registration always assigns the `resident` role; caretaker and owner accounts cannot be created by changing a request field.

Run auth utility tests with `npm test`.

## Current phases

Phase 1 establishes the Express app, environment configuration, Mongoose connection, graceful shutdown, and health endpoint. Phase 2 adds user, OTP challenge, and refresh session schemas; OTP-based authentication; JWT rotation/revocation; and active-account/RBAC middleware. Domain CRUD and privileged role provisioning are subsequent phases.
