# Service boundaries

## Scope and evidence

This map describes the integrated Java/Spring Boot hotel-booking application in this repository at P12c/P14. It is a modular monolith: one deployable Spring Boot process, one PostgreSQL hotel database, a separate payments PostgreSQL database, and Redis Streams. The source tree is the evidence for current ownership. Runtime failure observations are intentionally recorded as a lab checklist until run against Docker; do not report predicted behaviour as an observed result.

## What runs today

| Runtime / store | Data or capability | Writer / owner in the current design | Readers / crossings |
|---|---|---|---|
| Spring Boot application | Rooms, Reservations, Payments, Notifications, API, saga and read services | Respective module packages under `src/main/java/hotelbooking` | One process; dependencies cross module contracts |
| Hotel PostgreSQL primary | `rooms`, `reservations`, `idempotency_keys`, `notification_outbox`, `saga_log`, `distributed_decisions`, `front_desk_edits` | Rooms owns room rows; Reservations owns reservation and outbox writes; saga/reliability workflows own their records | Reservations and read services; replica serves ordinary availability reads |
| Hotel PostgreSQL replica | Replicated hotel database | PostgreSQL physical replication; no application writes | Availability read path; recent-write cookie routes to primary |
| Payments PostgreSQL | Payment participant tables | Payments module | Distributed booking/saga orchestration crosses through payment contract |
| Redis | Availability cache and `hotel:notifications` stream | Cache adapter / shared broker adapter; Reservations publishes outbox events | Rooms/availability reads and Notifications consumer |
| Email provider boundary | Email delivery side effect (currently a safe local simulation) | Notifications | Event payload crosses from Reservations via Redis stream |

The P14 change makes schema ownership explicit: `notification_outbox` remains in the hotel/public schema and belongs to Reservations; `notifications.emails` and `notifications.notification_deliveries` live in the Notifications schema and are accessed only by Notifications.

## One change, three ways

Example change: add a short note to the booking-confirmation email.

| Design | Change path | Operational consequence |
|---|---|---|
| Monolith | Change booking, email and persistence code in one application; one build and deployment | Lowest operational overhead, but boundaries can erode without module rules |
| Modular monolith (chosen now) | Reservations adds the note to the outbox event contract; Notifications maps it to its email contract; architecture tests enforce table ownership | One deployment remains; module contract and schema boundaries are reviewable and testable |
| Microservices | Reservations publishes a versioned event; independently deployed Notifications consumes it and owns its database/schema | Independent releases and scaling, but adds network failure, event versioning, service discovery/observability and deployment operations |

Splitting helps when independent release cadence, scaling or fault isolation is valuable enough to pay for network and operational complexity.

## Who owns what

| Capability | Owning module | Owned data | What crosses the boundary |
|---|---|---|---|
| Room catalogue / availability | Rooms | `rooms`; cache keys for availability | RoomCatalog contract; read/cache call |
| Booking / cancellation | Reservations | `reservations`, `idempotency_keys`, `notification_outbox` | RoomCatalog call; PaymentService call; confirmation event |
| Payment / refund | Payments | Payments database tables | PaymentService contract / 2PC participant protocol |
| Email and notification delivery | Notifications | `notifications.emails`, `notifications.notification_deliveries` | Public notification contract; consumes event from shared broker |
| Saga coordination | Saga / booking workflow within Reservations | `saga_log` and reservation state | Calls Reservations and Payments contracts |
| Shared infrastructure | `hotelbooking.broker` | No business-owned tables | Redis Stream transport only; no business decisions |

## What fails with what — lab record

| Experiment | Expected failure mode from current topology | Recovery / evidence to capture |
|---|---|---|
| Stop Redis, then book | The booking transaction still commits its reservation and outbox intent; the relay cannot publish and records an attempt/error. | Record reservation ID, outbox row, attempts/last_error; restart Redis and confirm eventual publication and delivery. |
| Restore Redis | Relay publishes pending events; consumer deduplicates by event ID before recording delivery. | Capture stream event ID, delivery row and email row. |
| Stop Payments database, then run distributed booking | Payment participant cannot complete; saga/2PC path should return or record a non-completed outcome depending on the endpoint used. | Capture HTTP result, saga/decision rows and final hotel/payment records. |
| Restart dependencies | Recovery depends on persisted outbox / saga / decision state, not on an in-memory notification callback. | Capture before/after database rows and application logs. |

**Runtime evidence status:** these are expected outcomes inferred from the implementation, not claimed as observed. Fill in timestamp, command, reservation/event IDs, and actual output after running the lab.

## Scorecard assumptions and decision context

The scorecard is in [scorecard.md](scorecard.md). Scores compare the three options against S1–S7. The planning-cost assumptions are stated in that file; no external monetary prices or unmeasured production metrics are claimed.
