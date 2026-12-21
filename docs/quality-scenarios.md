# P05–P14 — Stakeholders and quality scenarios S1–S7

| Stakeholder | Concern |
|---|---|
| Guest | Availability is correct; booking confirmation is clear; retry does not create duplicates. |
| Receptionist | Reservation status and room assignment stay consistent during concurrent edits. |
| Hotel manager | Payment and booking outcomes reconcile; operational failures are visible. |
| Support operator | A failed notification can be retried without recreating a booking. |
| Platform engineer | Modules can change independently; infrastructure failures are diagnosable. |

## Measurable scenarios

| ID | Quality | Stimulus and environment | Expected response | Measure / acceptance target |
|---|---|---|---|---|
| S1 | Performance | 50 concurrent availability requests against a warm Redis cache | Return cached room list without a database query for each request | At least 90% cache hit ratio in a warmed, stable test; record p50/p95 latency |
| S2 | Availability | Redis becomes unavailable during room search | Application reads PostgreSQL and serves the request | No 5xx caused solely by Redis; fallback recorded in logs |
| S3 | Consistency | Two app instances attempt the last room for the same dates | Exactly one active reservation is committed | Database invariant permits one overlapping active booking |
| S4 | Reliability | Confirmation relay is stopped after booking commit | Outbox row remains pending and can be relayed after restart | Every committed booking has its notification event in the same transaction |
| S5 | Modifiability | Replace email transport with SMS | Booking and reservation rules remain unchanged | BookingService depends on NotificationSender contract only |
| S6 | Security / integrity | Client repeats an uncertain POST with the same idempotency key | Same reservation ID is returned; altered body is rejected | One reservation per key; altered payload returns HTTP 409 |
| S7 | Release independence | Change the email subject or provider adapter while Reservations is stable | The Notifications implementation can be changed behind its public Note contract and ownership test without changing reservation persistence | Module-level source change is limited to Notifications; after future service extraction, a separately deployable Notifications release must pass its contract tests without a Reservations release |

### Measurement record

The scenarios above define measurable acceptance criteria. Runtime measurements are intentionally not fabricated: run `mvn test`, start Docker services, capture request timings, and enter actual values in `cache-experiment.md` and `two-phase-cost.md` on the target machine. S7 is an architectural release-independence scenario, not a claim that this modular monolith can already deploy individual modules independently.
