# PGConnect — ERD (Phase 0)

Phase 0 has no domain entities yet. The only persisted entity is the Android client's
local cache of the backend readiness probe.

## Android (Room) — local cache

```
probe_results
  id (PK)        INTEGER   -- always 1 (single-row cache)
  status          TEXT      -- "UP" / "DOWN" / "UNKNOWN"
  checkedAtEpochMs INTEGER  -- last probe time
```

## Backend (MongoDB) — none yet

No collections in Phase 0. Future phases will add (per AGENTS.md §2, §13):

- `users` (owner, caretaker, resident roles)
- `pgs` (paying‑guest properties)
- `rooms`, `beds`
- `residents` (tenant records)
- `rent_charges`, `payments`
- `expenses`
- `maintenance_tickets`
- `notices`

Indexes and constraints will be defined when those collections are introduced, along
with the Flyway/Mongo migration scripts in `pgconnect-api-java/src/main/resources/db/migration/`.

## Notes

- All backend collections will be scoped by `ownerId` (caretaker/resident access
  enforced via membership checks).
- Monetary values stored as integer paise (avoid floating point).
- Soft deletes via `deletedAt` timestamp; hard deletes only on user request.
