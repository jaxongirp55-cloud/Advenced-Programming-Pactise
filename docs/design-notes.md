# Design notes — P04–P14

## P04 — Refactor without changing behaviour

`BookingService` receives `ReservationStore` and `NotificationSender` interfaces. `Main` is the composition root. The in-memory store and email sender are replaceable implementations. Dates use half-open ranges `[checkIn, checkOut)`, so a guest checking out on a date does not conflict with a guest checking in that same date. R6: a notification failure must not lose an already saved reservation.

The P04 race mode intentionally demonstrates the pre-database check-then-save race. Run `java -cp target/classes hotelbooking.Main --race`. Do not treat the double booking in this isolated P04 example as acceptable final behaviour: P09 adds database concurrency protection.

## P05 — Bounded contexts

The business is divided into Rooms, Reservations, Payments and Notifications. The context glossary and rule ownership are recorded in `contexts.md`; quality scenarios and measurable outcomes are in `quality-scenarios.md`.

## P06 — Modular monolith

Public contracts live in each module's `api` package, domain types are separate from persistence adapters in `internal`, and ArchUnit checks guard module dependency direction. The modules are deployed as one Spring Boot process; this is not a microservice split.

## P07 — Capacity and API

The HTTP API is served on port 5080. PostgreSQL is the source of truth. The OpenAPI contract is `openapi.yaml`. The capacity worksheet in `capacity.md` exposes all assumptions so they can be changed rather than treated as production measurements.

## P08 — Cache correctness

Availability uses Redis cache-aside. Booking and cancellation invalidate availability keys. A 20-second TTL is a bounded fallback if invalidation is missed. `cache-experiment.md` records the procedure and deliberately leaves measured latencies blank until the lab is run on a real Docker host.

## P09 — Concurrency correctness

The final application serializes room-level writes using `SELECT ... FOR UPDATE` and also has a PostgreSQL exclusion constraint as the final invariant. Optimistic version updates and an in-process lock are compared in the P09 notes; an in-process lock alone is insufficient when more than one application process exists.

## P10 — Bounded asynchronous notifications

`QueuedNotificationSender` uses a finite-capacity queue and reports accepted, delivered and rejected work. Queue saturation produces explicit backpressure. The executor has a shutdown method; the final P12c route instead uses an outbox for durable notification intent.

## P11 — Safe retries

`IdempotentBookingService` claims an idempotency key and writes the reservation under the same primary-database transaction. The canonical request hash detects reuse of a key with a different payload. Clients must reuse both the key and the body when retrying an uncertain response.

## P12 — Read-your-writes

Availability reads normally use the physical PostgreSQL replica. A short-lived `hotel_last_write` cookie routes the user's immediate follow-up reads to the primary. Replica failures fall back to the primary. The replica slot is configured with a 1 GB WAL retention cap in the Compose command.

## P12b — Two-phase commit

The hotel and payments databases are separate PostgreSQL participants. Each participant prepares its local transaction; the coordinator writes a durable decision before phase two. `HOTEL_CRASH_BETWEEN_PHASES=true` simulates a coordinator crash after the COMMIT decision. Prepared transactions may block resources; recover them deliberately and verify `pg_prepared_xacts` is empty after the lab.

## P12c — Outbox, saga and version vectors

The outbox row is written in the booking transaction. A scheduled relay publishes it to Redis Streams; the consumer records event IDs to deduplicate at-least-once delivery. The booking saga holds the room, requests payment, confirms on success, and compensates by releasing the hold/refunding on failure. Payment capture is unique per reservation so retrying an uncertain payment does not debit twice. Version vectors classify updates as before, after, equal or concurrent; concurrent edits are surfaced rather than silently overwritten. Clients submit the vector they observed with the edit.

## P13 — Service-boundary design studio

The system is kept as a modular monolith for now. Reservations owns booking state and the transactional outbox; Notifications owns delivery records and email persistence; Payments owns its participant database; Rooms owns the room catalogue. The comparison across monolith, modular monolith and microservices is in `service-boundaries.md`; S1–S7 scoring and operational cost assumptions are in `scorecard.md`; ADR-009 records the decision and its reversal triggers. The new Service boundaries page in `diagrams/architecture.drawio` records call versus event crossings.

Runtime failure observations must be completed on the Docker host. The design notes and scorecard distinguish source-derived expectations from observations and do not invent measurements.

## P14 — Notifications as a clean module

The outbox writer and relay now live in `hotelbooking.reservations.internal`, because they write the Reservations-owned `notification_outbox` table. Both publisher and consumer use the shared `hotelbooking.broker.RedisStreamBroker` transport adapter. Notifications exposes `Note` as its public delivery value and owns `notifications.emails` plus `notifications.notification_deliveries`. `EmailService` is the only production component that writes the email table. `TableOwnershipTest` checks that other modules cannot reference Notifications-owned tables and that Notifications SQL stays inside its own schema.

Run `mvn clean test` from the repository root. Then run `docker compose up -d --wait`, verify `\dt notifications.*`, book a test reservation, and inspect the outbox, stream and Notifications tables. The tests and Docker-backed checks must be run on the project machine before reporting them as green.
