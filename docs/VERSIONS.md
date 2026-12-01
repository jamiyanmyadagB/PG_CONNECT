# PGConnect — versions (Phase 0)

## Environment

| Tool | Version |
|---|---|
| JDK | Temurin 21.0.13.1 LTS |
| Maven | Apache Maven 3.9.15 |
| Gradle | 9.3.1 wrapper (Android project) |
| Android SDK | platforms 34/35/36.1/37.0, build‑tools 34–37 |
| AGP | 9.1.1 |
| Kotlin | 2.2.10 |
| Docker | 29.4.0 / Compose v2.29.4 |
| Git | 2.56.0 |

## Backend dependencies

| Dependency | Version |
|---|---|
| Spring Boot | 4.2.0 (via spring‑boot‑starter‑parent) |
| spring‑boot‑starter‑web | 4.2.0 |
| spring‑boot‑starter‑validation | 4.2.0 |
| spring‑boot‑starter‑actuator | 4.2.0 |
| spring‑boot‑starter‑data‑mongodb | 4.2.0 |
| springdoc‑openapi‑starter‑webmvc‑ui | 3.2.1 |
| Testcontainers (mongodb, junit‑jupiter) | 1.21.4 |
| Mongo driver | 5.13.0 (managed by Spring Boot) |
| Java | 21 |

## Android dependencies

| Dependency | Version |
|---|---|
| Compose BOM | 2026.06.01 |
| Activity Compose | 1.13.0 |
| Lifecycle | 2.11.1 |
| Core KTX | 1.19.1 |
| Navigation Compose | 2.10.2 |
| Hilt | 2.60.1 (+ hilt‑navigation‑compose 1.4.0) |
| KSP | 2.2.10‑2.0.2 |
| Retrofit | 3.0.0 (+ converter‑kotlinx‑serialization 3.0.0) |
| OkHttp | 5.5.1 (+ logging‑interceptor 5.5.1) |
| kotlinx‑serialization‑json | 1.9.0 |
| Room | 2.8.5 |
| Material 3 | via Compose BOM |
| JUnit | 4.13.2 |
| ktlint plugin | 14.2.0 |
| Detekt | 1.23.8 |

## Licenses

| Asset | License |
|---|---|
| Plus Jakarta Sans (bundled font) | SIL Open Font License 1.1 — see `pgconnect-android/app/src/main/res/font/` |
| Design system icons (`ic_*.xml`) | Original artwork by the PGConnect team (24 dp grid, 1.8 dp rounded stroke); no third‑party artwork copied |
| Spring Boot & dependencies | Apache 2.0 |
| Compose / AndroidX / Hilt / Room / Retrofit / OkHttp / kotlinx‑serialization | Apache 2.0 |
| Testcontainers | Apache 2.0 |
| MongoDB | SSPL (server‑side only) |

## Fonts

- **Plus Jakarta Sans** — bundled as `pgconnect-android/app/src/main/res/font/plus_jakarta_sans.xml` (OFL 1.1). Used for all text styles (`PgType`).

## Icons

- 19 original vector drawables under `pgconnect-android/app/src/main/res/drawable/ic_*.xml`. Drawn on the 24 dp grid with 1.8 dp rounded strokes; no artwork from the reference image was copied.

## Notice

- `docs/screens/style-reference.jpeg` referenced by AGENTS.md §20 is not in the repository; the look was built from the written spec only.
- The backend (`pgconnect-api`) is an Express + Mongoose service on `develop`; AGENTS.md §2 expects a Java/Spring backend. Phase 0 adds `pgconnect-api-java/` as the Spring Boot skeleton; the Node service is left untouched and the conflict is recorded in PROGRESS.md.
