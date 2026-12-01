# AGENTS.md — PGConnect (Android app + Java backend)

> Read this whole file at the start of every session. It is the single source of truth for the project.
> If the user's screen images in `docs/screens/` differ from the text here, **the images win** — then tell the user what differed and update this file.

---

## 0. HOW YOU MUST WORK (non-negotiable)

1. **Linux bash only.** Every command you run and every instruction you give uses Linux bash (`./gradlew`, `./mvnw`, `docker compose`, `adb`). No PowerShell, no `D:\` paths. If you are on Windows, you must be inside WSL2/Ubuntu; check with `uname -a` and say so.
2. **Nothing is "done" until proven.** After every meaningful change, run the QA gate (section 14) and show real command output. Never write "should work" or "looks good". If a check fails: fix it and re-run the whole gate. Never delete, skip or weaken a test to make it pass. If you cannot fix it, revert and report.
3. **Small steps.** One vertical slice at a time (backend endpoint + Android screen + tests). Commit after every green slice with conventional messages (`feat:`, `fix:`, `test:`, `chore:`, `docs:`).
4. **Never guess versions.** Do not pick Kotlin/AGP/Compose/Spring/Java/library versions from memory. Use the official project generators (Android Studio template defaults / `start.spring.io` defaults / official release notes), prefer the current **stable** line, keep versions compatible, and record the chosen versions in `docs/VERSIONS.md` with the reason. Read the official docs for Razorpay, Cloudinary, Firebase/FCM, Spring Security before using them.
5. **Keep memory in files.** Your context is limited. Maintain `docs/PROGRESS.md` (what is done, what is in progress, what is next, how to see it, known issues, what was NOT tested). Update it at the end of every slice. Read it at the start of every session.
6. **Ask before big or risky things.** Before downloading anything large (Android SDK, system images, big Docker images), tell the user the expected size and wait for OK. Before adding any feature not listed in sections 9–10, do NOT build it; list it under section 17 and ask.
7. **Secrets:** never commit `.env`, keystores (`*.jks`, `*.keystore`), `key.properties`, `google-services.json`, service-account JSONs, API keys. Only `.env.example` with placeholders. Never print secrets. Never put tokens in URLs or commands.
8. **Git:** work on `feature/*` branches from `develop`; never force-push; never commit to `main`/`develop` directly; open a PR for each slice. Repo: `https://github.com/jamiyanmyadagB/PG_CONNECT.git` (private).
9. **KOORKON flag (section 16):** whenever something needs the human or a real account/payment/legal/GUI step you cannot do in code, STOP and print a `FOR KOORKON:` block.
10. **Be honest in reports:** end every report with `GATE RESULT: PASS` or `GATE RESULT: FAIL (reasons)` and a list of what you did NOT test.

---

## 1. PRODUCT

**PGConnect** — Paying-Guest accommodation management. ONE Android app, three role-based experiences, plus an AI layer.

| Role | Theme | Purpose |
|---|---|---|
| RESIDENT | Blue | Track rent and payments, report issues (AI-assisted), request services, read notices |
| CARETAKER | Green | Manage residents/rooms, complaints and tasks, payments and maintenance, AI daily priorities |
| OWNER | Purple | Revenue, occupancy, caretaker monitoring, analytics and reports, AI insights and recommendations |

Taglines: "Smarter PG Management. Happier Stays." / "One Platform · Three Dashboards · Real Problems · AI Powered".

Real-world problem areas the product must cover: **Maintenance** (AC, water, electricity…), **Payments** (rent, deposit, refunds), **Room & Resident** (allocation, check-in/out), **People & Security** (visitors, complaints, discipline), **Communication** (announcements, rules), **Food & Cleaning** (mess, housekeeping), **Owner Visibility** (analytics, reports).

**Role assignment (assumption — user to confirm):** self-signup creates either an OWNER (who then creates a PG) or a RESIDENT (who joins with a PG join code). CARETAKER accounts are only created by an owner invite. The client can never choose or change its own role anywhere else.

---

## 2. TECH STACK (locked — do not substitute without asking)

**Android app (`pgconnect-android`)**
- Kotlin, **Jetpack Compose**, Material 3, single `:app` module, package-by-feature.
- Architecture: MVVM + unidirectional data flow (`StateFlow` UI state, one-off events via `Channel`/`SharedFlow`), repository layer, domain use-cases only where logic is non-trivial.
- DI: **Hilt**. Navigation: **Navigation Compose** (type-safe routes). Async: Coroutines + Flow.
- Network: **Retrofit + OkHttp** + **kotlinx.serialization**; auth interceptor + authenticator for token refresh (single-flight refresh, no refresh storms).
- Local: **Room** (offline cache of key lists/dashboards), **DataStore** for prefs, tokens in **Android Keystore-backed encrypted storage** (never plain SharedPreferences, never logs).
- Images: Coil. Charts: Vico (or another Compose-native chart lib; justify in VERSIONS.md). Background: WorkManager. Push: Firebase Cloud Messaging. Payments: Razorpay Android SDK (checkout), verified server-side. Media pick/capture: Photo Picker + CameraX (or system camera intent) — request only needed permissions at the moment of use.
- Build: Gradle Kotlin DSL + **version catalog** (`gradle/libs.versions.toml`). Build types `debug`/`release`; product flavors `dev` (points to local/dev API) and `prod`. API base URL comes from `BuildConfig`, never hardcoded in code.
- Quality: ktlint/spotless + detekt + Android Lint, all in the gate. `minSdk` 26 unless the user says otherwise; `compileSdk`/`targetSdk` = current stable and must satisfy Google Play's current target-API requirement (look it up in official docs, do not guess).

**Backend (`pgconnect-api`)**
- **Java 21 (LTS)** + **Spring Boot 3.x** (current stable line) + Maven wrapper (`./mvnw`).
- Spring Web, **Spring Security** (stateless JWT), Spring Validation, **Spring Data MongoDB**, Spring Scheduling, Spring Actuator, **springdoc-openapi** (Swagger UI in dev), Bucket4j (rate limiting, behind an interface so Redis can replace it later), Lombok optional (records preferred for DTOs), MapStruct optional.
- External: Razorpay Java SDK (or plain HTTP client per official docs), Cloudinary Java SDK, Firebase Admin SDK (FCM), LLM provider via an `AiClient` interface (default Gemini; swappable). Sentry optional.
- Style: layered `controller → service → repository`, DTOs separate from documents, centralized `@RestControllerAdvice` error handling, constructor injection only.

**Database:** **MongoDB** (Spring Data MongoDB). Local dev: `mongo` in docker compose, started as a **single-node replica set** (so transactions work). Production: MongoDB Atlas (connection string via env). Design as documents: **embed** what is always read together (beds inside room, comments/media inside complaint); **reference** large or independently queried data (payments, allocations, notifications).

**DevOps:** Docker (multi-stage, non-root, healthcheck), docker-compose, GitHub Actions (backend tests + Android build/tests/lint + secret scan + audit), `.gitattributes` with `* text=auto eol=lf`.

---

## 3. REPO LAYOUT

```
PG_CONNECT/
  AGENTS.md
  docs/ { API.md, ERD.md, TEST_PLAN.md, PROGRESS.md, VERSIONS.md, screens/ }
  pgconnect-api/            # Java/Spring Boot
    src/main/java/com/pgconnect/api/{config,security,common,auth,user,pg,room,allocation,complaint,notice,task,payment,notification,media,ai,report,visitor,mess,housekeeping,rule,service}/
    src/main/resources/{application.yml,application-dev.yml,application-prod.yml}
    src/test/java/...
    Dockerfile, .dockerignore, pom.xml, mvnw
  pgconnect-android/        # Kotlin/Compose
    app/src/{main,test,androidTest,debug}/...
    app/src/main/java/com/pgconnect/app/{core,designsystem,navigation,data,domain,feature}/
    feature/{auth,resident,caretaker,owner,ai,notifications,shared}
    gradle/libs.versions.toml, build.gradle.kts, settings.gradle.kts
  docker-compose.yml, .env.example, .gitignore, .gitattributes
  scripts/ { qa-backend.sh, qa-android.sh, seed.sh, disk-report.sh, clean.sh }
  .github/workflows/ { ci.yml }, .github/dependabot.yml
```

Android applicationId is **permanent after Play publishing**. Use `com.pgconnect.app` as a TEMPORARY placeholder and raise a KOORKON asking the user to choose the real one before the first Play upload.

---

## 4. HOW THE USER SEES THE APP (must work, must be documented and proven)

The user must be able to run the Android app and see real data from the backend. Provide, test and document in README all three paths:

1. **Emulator:** app reaches host backend at `http://10.0.2.2:8080` (debug `dev` flavor only).
2. **Real phone via USB:** `adb reverse tcp:8080 tcp:8080` then base URL `http://localhost:8080`; or the PC's LAN IP. Document exact commands.
3. **CI-built APK:** GitHub Actions builds `app-dev-debug.apk` and uploads it as an artifact so the user can install it without a local Android SDK. Pair it with a deployed or tunneled backend URL (KOORKON for hosting/tunnel).

Rules: cleartext HTTP is allowed ONLY in the debug build via a debug-only network security config; **release is HTTPS only**. The `dev` flavor has a visible, tappable "server URL" setting (debug builds only) so the user can switch API URLs without rebuilding.
`scripts/seed.sh` loads demo data (see section 12) so every screen has content on first launch. Add a "How to see it" section to `docs/PROGRESS.md` after every slice with the exact demo steps and demo logins.

---

## 5. BACKEND ARCHITECTURE RULES

- Base path `/api/v1`. JSON only. Consistent error body: `{"error":{"code":"...","message":"...","details":[...],"traceId":"..."}}`. Never leak stack traces or internal ids of other tenants.
- **Money:** `long` amount in **paise**, currency `INR`. Never `double`/`float` for money.
- **Time:** `Instant` stored in UTC; return ISO-8601; the app formats to local time.
- **Pagination** on every list endpoint (`page`, `size` with a hard max). **Indexes** for every frequent query (pgId+status, residentId, roomNumber per PG, dueDate+status). Declare indexes in code and verify them in an integration test.
- **Validation** with Bean Validation on every request DTO. **Whitelisted fields** only: never bind request bodies directly onto documents (no mass assignment: a resident must not be able to set `status`, `assignedTo`, `role`, `amount`).
- **Tenancy/ownership is derived from the token + DB, never from ids in the request body.** Resident → only own allocation/complaints/payments and own PG's notices. Caretaker → only PGs they are assigned to. Owner → only PGs they own. Write explicit IDOR tests.
- **Auth:** OTP (email first; phone/SMS later — see KOORKON) + short-lived access JWT (~15 min) + refresh token (long-lived, **rotated on every use**, stored hashed, **reuse detection revokes the whole session family**). OTP stored hashed, expires, max attempts, per-account AND per-IP rate limits. Responses must not reveal whether an account exists (identical status/message for existing vs unknown accounts). BCrypt/Argon2 for any password. In dev, OTP may print to the console; in prod it must fail closed until a real provider is configured.
- **Health:** Actuator `/actuator/health/liveness` and `/readiness` (readiness includes Mongo). The server must start and stay up even if Mongo is down (readiness = DOWN, liveness = UP) and recover when Mongo returns.
- **Check-in/bed allocation** must be atomic: conditional update (bed `available` → `occupied`) or a transaction, so two simultaneous check-ins cannot take the same bed. Test the race.
- **Payments:** amount/currency/ownership always come from our DB. Create the Razorpay order server-side (idempotent: reuse an open order). `/verify` is only a fast UI confirmation; the **webhook is the source of truth**. Verify the webhook signature on the **raw body** with constant-time comparison; deduplicate events (idempotent); enforce a payment state machine (`CREATED → PENDING → PAID | FAILED`, `PAID → REFUNDED`, `CASH_PAID`); illegal transitions rejected and tested.
- **Media:** Cloudinary **signed** uploads; server decides folder and limits; the client never gets the API secret. Validate type/size/count; verify the reported asset belongs to the allowed folder before storing metadata.
- **Notifications:** always store in-app notification; push through FCM best-effort (a failed push never fails the request); remove invalid device tokens; sender behind an interface so tests use a fake.
- **Scheduled jobs:** monthly bill generation, due-soon and overdue reminders, recurring-issue detection, daily insights, daily caretaker priorities. Jobs must be idempotent and safe to run twice.
- **Logging:** structured, with a correlation/trace id; never log OTPs, tokens, secrets or full PII.

---

## 6. ANDROID ARCHITECTURE RULES

- Every screen = `Screen` composable (stateless, takes `UiState` + callbacks) + `ViewModel` exposing `StateFlow<UiState>`. Use `collectAsStateWithLifecycle()`. State hoisting everywhere.
- `UiState` is a sealed model with explicit **Loading / Content / Empty / Error** (with retry). Every screen must render all four states and has a `@Preview` for each.
- No blocking work on the main thread; no network in composables. Repositories return `Flow`/`Result` mapped to domain models; DTO ↔ domain ↔ UI mappers are separate and unit-tested.
- Offline behavior: lists/dashboards are cached in Room and shown immediately, refreshed in the background; show a subtle "offline / last updated" indicator; writes that fail show a clear retryable error (no silent loss).
- Role routing: after login, the role from the token claims selects the nav graph (Resident / Caretaker / Owner). A user can never navigate into another role's graph (guard in navigation AND the backend enforces it).
- Theming: one design system module/package with three Material 3 color schemes (blue/green/purple), shared components (StatCard, StatusChip, PriorityChip, ListCard, EmptyState, ErrorState, LoadingSkeleton, BedGrid, ChartCard, ChatBubble, SuggestionChip), consistent spacing/typography. Support dynamic type scaling, edge-to-edge, and light mode (dark mode only if proposal 2 is approved).
- Accessibility: `contentDescription` on icons/images, 48dp minimum touch targets, sufficient contrast, semantics usable by TalkBack.
- Performance: `LazyColumn` with stable `key`s, avoid unnecessary recomposition, `remember`/`derivedStateOf` where needed, image sizing via Coil. Enable StrictMode in debug builds.
- Security: tokens in encrypted storage; `android:allowBackup="false"` (or exclude sensitive data); no secrets in the APK (only the Razorpay **key id** is public); R8/minify enabled in release with keep rules **verified by building and launching the release build**; certificate pinning optional/later; no logging of PII/tokens in release.
- Permissions: ask at point of use (camera, photos, notifications on Android 13+), handle denial gracefully, explain why.
- Errors: map network/HTTP errors to friendly messages; 401 triggers one refresh then logout; never crash on malformed responses.
- Release readiness: proper app name/icon (adaptive), splash screen API, `INTERNET` permission in the main manifest, versionCode/versionName from one place.

---

## 7. DATA MODEL (MongoDB collections — define Mongoose-style fields as Java `@Document` classes with validation + indexes)

- **users**: name, email, phone, role, status, pgIds[], fcm via `deviceTokens`, createdAt. Unique indexes on email/phone (sparse as needed).
- **otp_challenges**, **refresh_sessions** (hashed tokens, family id, revokedAt, expiresAt; TTL index).
- **pgs**: name, address, ownerId, caretakerIds[], joinCode, rules[], rentDefaults, mess config.
- **rooms**: pgId, roomNumber (unique per PG), floor, type, amenities[], `beds[]{label,status(available|occupied|maintenance),residentId?}`, photos[].
- **allocations**: residentId, pgId, roomId, bedLabel, rentPaise, depositPaise, startDate, endDate, status(active|ended), moveOut info.
- **payments**: residentId, pgId, allocationId, period, `items[]{type(rent|electricity|maintenance|deposit|other),amountPaise}`, totalPaise, status, razorpay{orderId,paymentId,signatureVerified}, method, dueDate, paidAt, receiptNumber (unique), markedBy, refund info.
- **complaints**: residentId, pgId, roomId, title/description, location, urgency, category, aiSuggestion{category,priority,confidence,suggestedAction}, status(pending|in_progress|resolved), assignedTo, `media[]`, `comments[]`, slaDueAt, resolvedAt, timestamps. Human-readable id like `CM-104` (per-PG counter).
- **tasks**: pgId, type(cleaning|maintenance|other), title, assignedTo, dueDate, status, relatedComplaintId?, priority.
- **notices**: pgId, title, body, type(announcement|rule|alert), createdBy, audience, publishedAt.
- **notifications**, **device_tokens**.
- **expenses**: pgId, category(maintenance|utilities|cleaning|others…), amountPaise, date, note, addedBy.
- **visitors**: pgId, residentId, visitorName, purpose, expectedAt, checkInAt, checkOutAt, status, passCode.
- **mess_menus**: pgId, weekday/date, meals[]; **housekeeping_schedules**: pgId, area, frequency, assignedTo, log[].
- **service_requests**: residentId, pgId, type(cleaning|laundry|other), status, notes.
- **room_change_requests**: residentId, fromRoom, preferredRoom, reason, status, decidedBy.
- **violations** (discipline): residentId, pgId, ruleRef, description, severity, reportedBy, status.
- **ai_insights**: pgId, kind(daily|weekly|recurring|predictive), payload(JSON), generatedAt.
- **audit_log** (security-relevant actions: role/PG changes, payment overrides, cash marks).

Write the full schema, field types, indexes and relationships to `docs/ERD.md` before coding each module.

---

## 8. API SURFACE (document every endpoint in `docs/API.md`: method, path, roles, request, response, errors)

`/auth` register, login, verify-otp, refresh, logout · `/me` profile, device-tokens · `/pgs` create/read/update, join-code, invite caretaker · `/pgs/{id}/rooms` CRUD + beds · `/allocations` check-in, check-out, list · `/residents` list/detail (caretaker/owner) · `/complaints` create/list/detail/comment/assign/status/media · `/notices` · `/tasks` · `/payments` bills, me, order, verify, cash, receipt, refund · `/webhooks/razorpay` · `/media/sign` · `/notifications` · `/dashboard/resident|caretaker|owner` (aggregated stats) · `/reports/revenue|expenses|occupancy` (+ CSV/PDF export) · `/expenses` · `/visitors` · `/mess` · `/housekeeping` · `/rules` · `/services` · `/room-change-requests` · `/violations` · `/ai/categorize|chat|insights|priorities|suggest-notice|suggest-message`.
Generate OpenAPI via springdoc; keep `docs/API.md` and the OpenAPI spec consistent (a test or CI step should fail if they drift badly).

---

## 9. FEATURES BY ROLE (build ALL of these; order is in section 15)

### 9.1 Common
Splash → onboarding → login/register (OTP) → role routing → profile/settings → notifications list (read/unread) → logout (also unregisters push token). Friendly empty/error/offline states everywhere. Pull-to-refresh on lists.

### 9.2 RESIDENT — bottom nav: Home · Complaints · Payments · More
- **Home / Dashboard:** greeting ("Hello, <name>"), room + PG name, **rent-due card** (amount, "due in N days", Pay Now), quick actions (My Room, Complaints, Payments, Notices), **Recent Updates** feed (e.g., "Water maintenance tomorrow") with "View All".
- **Raise Complaint (AI-powered):** description, **Add Photo/Video** (multiple, thumbnails, remove), **Location** dropdown (e.g., Bathroom – Room 203), **Urgency** segmented Low/Medium/High (default Medium), Submit. On submit/while typing the app calls the AI categorize endpoint and shows the suggested category/priority (user can accept/override). Upload progress, retry, and validation.
- **Complaints:** list with status chips, detail with timeline + comment thread, status Pending → In Progress → Resolved, resolution photo visible.
- **Payments:** current-month card (month, status chip "Pending/Paid"), breakdown (rent, electricity, maintenance), total, **Pay Now** (Razorpay checkout), **Payment History** (month, amount, Paid chip), receipt view; deposit and refund status.
- **AI Assistant:** chat UI with quick-suggestion chips ("Show my payment history", "How to request room change?", "Report a maintenance issue"); answers use only the caller's own data; chips can deep-link to screens.
- **More:** My Room (room, bed, roommates' first names only, amenities), Notices & announcements (+ rules), Service requests (cleaning/laundry/other), Room-change request, Visitors (pre-register a visitor), Mess menu, Profile, Settings, Logout.

### 9.3 CARETAKER — bottom nav: Dashboard · Residents · Rooms · More
- **Dashboard:** "Good Morning, <name>", PG name, **stat tiles** (Residents, Occupied Rooms, Vacant Beds, Pending Complaints, Overdue Payments, Cleaning Tasks), **Today's Priority** list (AI-ranked, High/Medium chips: e.g., water leakage – Room 302, electrical issue – Room 107, 3 overdue complaints), **View All Tasks** button.
- **Complaints Management:** tabs All · Pending · In Progress · Resolved; cards with id (#CM-104), title, room, priority chip, "2h ago"; detail with assign, change status, comment, add **resolution photo**, close.
- **Room & Bed Management:** room detail (e.g., Room 204, Occupied), Bed A/Bed B with resident or Available, **bed photo grid** (A B C D) with legend Occupied / Available / Maintenance, mark maintenance, **check-in / check-out**, room allocation, room-change request approvals.
- **Residents:** searchable list, profile, rent status, mark cash payment (with receipt), send reminder, discipline/violation records.
- **AI Assistant (caretaker):** "What do I need to handle today?" → numbered priority list (water leakage Room 302 (High), electrical Room 107 (High), 3 overdue complaints (Medium), follow-up with 5 residents, cleaning scheduled for Floor 2) with "Show more details".
- **More:** Tasks (create/assign/complete), Cleaning/housekeeping schedule + log, Visitor log (check-in/out), Post announcements/notices/rules, Mess menu management, Service requests queue, Profile, Settings, Logout.

### 9.4 OWNER — bottom nav: Dashboard · Analytics · Finance · More
- **Owner Dashboard (PG Performance):** **occupancy donut** (e.g., 87%), **Monthly Revenue** (₹ with % vs last month), **Pending Rent**, **Open Complaints**, **Caretaker Activity** score %, **Revenue Trend** line chart (last 6 months).
- **AI Analytics & Insights:** insight cards (e.g., occupancy up 8% this month; water complaints are 34% of total; Room 204 has repeated AC issues; revenue up 12%), **Recommendations** (e.g., inspect AC in Room 204; check water supply on 3rd floor), "Ask anything…" chat.
- **Caretaker Monitoring:** today's summary tiles (Tasks Completed, Complaints Handled, Residents Assisted, Pending Tasks, Avg Response Time), **Recent Activity** timeline (checked Room 204, resolved water complaint, added new resident…).
- **Financial Report:** tabs **Revenue · Expenses · Occupancy**; Monthly Revenue (₹, % change); bar chart by month; **Top Expenses** list (Maintenance, Utilities, Cleaning, Others) with amounts; add/edit expenses; **export PDF/CSV**.
- **Management (More):** add/edit PG, rooms and beds, add/remove caretakers (invite), set rent defaults/rules, view residents, deposits and refunds, violations, mess config, notices, audit log, Profile, Settings, Logout.

---

## 10. AI FEATURES (backend-driven; LLM only ever called from the backend)

1. **Smart Complaint Categorization** (`/ai/categorize`): auto-detects issue type, priority and suggested action from text (+ location/urgency).
2. **Recurring Problem Detection**: finds repeated issues (same room/category, e.g., ≥3 in 30 days) and alerts the right people; powers "Room 204 repeated AC issues".
3. **Predictive Maintenance**: start rule-based (frequency, age, seasonality), flag likely upcoming problems before they become serious.
4. **AI Insights & Reports** (`/ai/insights`, scheduled daily/weekly): analyzes data and gives useful recommendations to the owner.
5. **Smart Suggestions** (`/ai/priorities`, `/ai/suggest-notice`, `/ai/suggest-message`): daily task priorities for caretaker; drafts for messages and notices.
6. **Role-aware Chat** (`/ai/chat`): resident / caretaker / owner assistants with strict data scoping.

Rules: strict **JSON output with a documented schema**, validated server-side; **timeout + retry limit + deterministic rule-based fallback** so the app never blocks on the AI; send the minimum data (no phone/email/ids not needed); never let a user's chat reach another user's data (fetch scoped data server-side, do not pass raw DB access to the model); prompt-injection hardening (treat user text as data, never as instructions); per-user rate limits and a cost cap; log prompts/responses without PII; unit-test prompt builders and parsers with recorded fake responses.

---

## 11. CROSS-CUTTING REQUIREMENTS

Input validation both sides; consistent loading/empty/error UX; idempotent writes where retries can happen (payments, check-in); localisation-ready strings (all UI text in `strings.xml`); no hardcoded colors/sizes outside the design system; ₹ formatting with Indian digit grouping; relative time ("2h ago") from timestamps; deep links from notifications to the right screen; app and server versions tolerated (backend adds fields without breaking old app builds; add `GET /api/v1/meta/min-app-version` to support a forced-update screen later).

---

## 12. SEED DATA (`scripts/seed.sh`, idempotent)

One PG ("Sunrise PG"), 1 owner, 1 caretaker ("Suresh"), ~12 rooms with beds (some occupied/available/maintenance), ~10 residents (incl. "Rahul" in Room 203/204), a few months of payments (paid + pending + overdue), complaints in every status (#CM-101…104 style), notices, tasks, expenses (Maintenance/Utilities/Cleaning/Others), visitors, mess menu. Print demo logins in the console (dev OTP is shown in logs). The seed must make every dashboard show realistic numbers and charts.

---

## 13. TESTING STRATEGY (build tests with each slice; no slice merges without them)

### 13.1 Backend (JUnit 5, Mockito, AssertJ, Testcontainers, MockMvc/REST-assured)
- **Unit:** services, mappers, OTP/JWT utilities, payment state machine, AI prompt builders/parsers/fallbacks, money math (integers only), date/period logic.
- **Repository/slice:** `@DataMongoTest` with a real MongoDB via **Testcontainers** (replica set if transactions are used). Verify indexes exist and unique constraints work.
- **Integration (full stack):** `@SpringBootTest` + Testcontainers: register → verify OTP → tokens → protected route; refresh rotation and **reuse detection**; logout/revocation; RBAC (403 wrong role, 401 no token); validation (400); pagination limits.
- **Security tests:** IDOR for every resource (resident A vs B, caretaker PG1 vs PG2, owner vs other owner); mass-assignment attempts; role self-escalation attempts; account-enumeration (identical responses); rate limiting; CORS; error bodies leak nothing.
- **Concurrency:** two simultaneous check-ins on one bed → exactly one wins. Duplicate "pay" clicks → one order.
- **Payments:** forged signature rejected (verify + webhook); webhook replay processed once; webhook-before-verify ordering; amount tampering ignored; illegal state transitions rejected (Razorpay SDK/HTTP mocked).
- **Contract:** OpenAPI spec generated and checked in; Android DTOs validated against it in a test or script where feasible.
- **Resilience/performance smoke:** server stays up with Mongo down (readiness DOWN) and recovers; p95 latency of key endpoints on seed data under a stated threshold; no request >5 s.
- **Coverage:** JaCoCo; target ≥ 80% on service/security packages (report real numbers; do not game it).

### 13.2 Android
- **Unit (JVM):** JUnit + **MockK** + **Turbine** + coroutines-test: ViewModels (state transitions for Loading/Content/Empty/Error), repositories (with **MockWebServer** for real HTTP parsing, error codes, malformed JSON), mappers, token refresh interceptor (concurrent 401s refresh once), formatters (₹, dates).
- **Room:** DAO and migration tests (in-memory DB); schema export enabled.
- **Compose UI tests** (`createComposeRule`/Hilt): each screen's Loading/Empty/Error/Content states, form validation (complaint form), role-based navigation, bottom-nav per role, payment screen states, chat screen. Use semantics tags/testTags; no flaky sleeps (use idling/`waitUntil`).
- **Instrumented/integration:** Hilt-injected test app with a **fake API (MockWebServer)** to run full flows: login → role routing → home → create complaint → see it in list. Optionally one smoke test against the real local backend seeded by `seed.sh`.
- **App testing (manual + scripted):** `docs/TEST_PLAN.md` with step-by-step checklists per role (happy paths, error paths, airplane mode, backend down, token expiry, rotation, permission denial, low-memory/process-death restore, large font scale, TalkBack basics, small and large screens, API 26 and latest). Record results and device/API level in `docs/PROGRESS.md`.
- **Static:** `./gradlew lint ktlintCheck detekt` must be clean (zero errors; warnings explained).
- **Release build check:** `assembleRelease` and `bundleRelease` must succeed AND the minified release APK must be launched and walked through (login, a list, a payment screen) to catch R8/permission bugs.
- **CI:** run unit tests + lint + assemble on every PR; instrumented tests on an emulator in CI where feasible (KVM-enabled runner) or document as manual if not.

---

## 14. QA GATE (run after every slice; show real output)

**Backend (`scripts/qa-backend.sh`):**
1. `./mvnw -q clean verify` (compile, unit + integration tests with Testcontainers, JaCoCo)
2. dependency check (e.g., OWASP dependency-check or `mvn versions`/audit equivalent) — no new HIGH/CRITICAL
3. build image and `docker compose up -d` (api + mongo replica set)
4. liveness/readiness checks; smoke test every endpoint built so far (happy + one error path) with `curl`
5. resilience: stop mongo → server stays up, readiness DOWN → start mongo → recovers
6. performance: 20 requests per key endpoint, report avg/max, flag >500 ms local, fail on >5 s
7. graceful shutdown (SIGTERM) and port released; no unhandled exceptions in logs
8. regression: re-run earlier slices' smoke tests
9. git hygiene: no secrets/keystores/node_modules/build outputs staged

**Android (`scripts/qa-android.sh`):**
1. `./gradlew clean`
2. `./gradlew lint ktlintCheck detekt`
3. `./gradlew testDevDebugUnitTest` (all unit tests)
4. `./gradlew assembleDevDebug assembleProdRelease bundleProdRelease` (release uses a debug-signed config until a real keystore exists)
5. instrumented/Compose tests on an emulator or device if available (`./gradlew connectedDevDebugAndroidTest`); if none available, say so and mark NOT RUN (never claim pass)
6. install and launch the debug APK against the seeded local backend and walk the slice; capture `adb logcat` for crashes/ANRs (`adb logcat -d | grep -E "FATAL|ANR"` must be empty)
7. disk report (`scripts/disk-report.sh`): repo size, build dir size, Docker usage

Finish with a table of every check: PASS / FAIL / NOT RUN with evidence, then `GATE RESULT: ...` and "NOT tested: ...".

---

## 15. BUILD ORDER (vertical slices; each slice = API + Android + tests + docs + gate)

- **Phase 0 — Walking skeleton:** repo layout, docs skeleton, backend (health, error handling, Mongo replica-set compose), Android app (theme, nav shell, role placeholders, network layer), CI, seed script, **proof the app on a device/emulator shows backend data** (e.g., a debug "server status" screen calling readiness).
- **Phase 1 — Auth & roles:** OTP login/register, JWT + refresh rotation, role routing, owner creates PG, caretaker invite, resident join code. Full security tests.
- **Phase 2 — Resident core:** Home, Raise Complaint (+media upload), Complaints list/detail/comments, Notices, My Room, notifications list.
- **Phase 3 — Payments:** bills, Razorpay checkout (test mode), webhook, history, receipts, cash payments (caretaker side API), overdue job.
- **Phase 4 — Caretaker:** Dashboard stats, Complaints Management, Room & Bed Management (check-in/out), Residents, Tasks, notices posting.
- **Phase 5 — Owner:** Dashboard KPIs and charts, Caretaker Monitoring, Financial Report (revenue/expenses/occupancy, expenses CRUD, export), Management screens.
- **Phase 6 — AI:** categorize, recurring detection, predictive (rule-based), daily priorities, insights, role-aware chat, smart suggestions; all with fallbacks.
- **Phase 7 — Remaining modules:** visitors, mess, housekeeping, rules, service requests, room-change requests, discipline/violations, deposits and refunds, audit log.
- **Phase 8 — Hardening:** full security review, accessibility pass, performance profiling, release build walk-through, full manual test plan on real device, fix list.
- **Phase 9 — Release prep:** Docker/CD, production config, Play Store assets/forms checklist (KOORKON items), signed AAB, closed-testing plan.

Do not start the next phase until the current phase's gate is PASS and `docs/PROGRESS.md` is updated. At the start of each phase, write the slice's API contract into `docs/API.md` first.

---

## 16. THE "FOR KOORKON" FLAG

Whenever you reach something that needs the human or a real account/organization/payment/legal entity — anything you cannot do in code — STOP and print exactly:

```
FOR KOORKON: <one-line description of what is needed and why>
STEPS:
1. <first concrete step>
2. <second concrete step>
...
```

Then keep building everything you can around the gap, using clearly marked `TODO` placeholders in `.env.example`. Do not pretend it is done.

Trigger it for: GitHub authentication/repo settings; MongoDB Atlas account and connection string; OTP delivery provider (email SMTP or SMS — note that SMS in India commonly needs sender/template registration, so recommend email OTP first and let the user decide); Razorpay account/test keys/webhook secret and a public tunnel URL for local webhooks; Cloudinary keys; Firebase project, `google-services.json`, service-account key (stored outside git); LLM API key; domain/DNS/SSL/hosting; Google Play Developer account, permanent applicationId, upload keystore generation and backup, privacy policy URL, Data Safety and content-rating forms, store listing assets, closed-testing testers; installing Android SDK/Docker/WSL on the user's machine; any decision that is the user's (business name, pricing, cloud provider).

---

## 17. PROPOSED EXTRA FEATURES — DO NOT BUILD until the user confirms each

1. App lock with biometrics/device credential.
2. Dark theme + English/Hindi language toggle.
3. Rent receipts as shareable PDFs (share to WhatsApp/email).
4. Notice read-receipts and simple resident polls.
5. Mess meal rating/feedback with weekly summary for owner.
6. Emergency contacts/SOS screen (owner, caretaker, ambulance/fire).
7. Move-out checklist with deposit settlement workflow.
8. Owner audit-log viewer (who changed what, when).

When the user replies with approvals, move approved items into section 9 and schedule them in section 15.

---

## 18. DON'TS

- Don't build three apps; it is one app with three role graphs.
- Don't call the LLM or Razorpay secret from the Android app. Don't ship any secret in the APK.
- Don't trust the client for payment success, role, amount, or ownership.
- Don't use mock data in finished screens; all data comes from the API (mocks only inside tests/previews).
- Don't skip empty/error/loading states, accessibility, or tests "for later".
- Don't use deprecated Android/Spring APIs when a current stable alternative exists.
- Don't commit generated/build/IDE files, large binaries, or secrets. Report any repo file over 1 MB.
- Don't expand scope silently. Don't claim success without evidence.

---

## 19. START HERE

1. Print the environment proof (`uname -a`, `java -version`, `docker --version`, `git --version`, disk free). If Java 21, Docker or Android SDK are missing, raise KOORKON blocks with install steps and expected sizes; wait for OK before big downloads.
2. Create `docs/PROGRESS.md`, `docs/VERSIONS.md`, `docs/TEST_PLAN.md` skeletons.
3. Execute **Phase 0** and report with the QA gate table.
