# Advanced Programming Practices Portfolio P01–P12c

A progressive portfolio for Advanced Programming Practices P01–P12c. P01 contains the project-baseline planning and peer-review evidence; P02 contains the operating-system process lab in Python; P03–P12c build the hotel-booking application in Java/Spring Boot.

## What is included

- `P04/` — standalone P04 Java snapshot, including the eight JUnit tests, diagrams and P04 notes.
- `src/main/java/` — progressive modular-monolith implementation: Rooms, Reservations, Payments, Notifications, API, caching, read routing, idempotency, 2PC, saga, outbox relay and version vectors.
- `src/test/java/` — unit, module-boundary, retry, concurrency-policy, bounded-queue and distributed-transaction tests.
- `db/` + `docker-compose.yml` — PostgreSQL primary, physical read replica, separate payments database and Redis broker.
- `docs/` — quality scenarios, contexts, capacity, OpenAPI, experiment traces and ADR-001…ADR-008.
- `diagrams/architecture.drawio` — P05 context map and P06 module view.
- `tools/` — P09 strategy comparison and P10 queue burst driver.

## Requirements

- Python 3.10+ for the P02 standard-library lab
- Java 21+ and Maven 3.9+ for the later Java projects
- Docker Desktop with Docker Compose for database/Redis-backed practices
- P01 is planning-only and does not require a compiler

The container used to assemble this submission has Java 21, but Maven and Docker are not installed and outbound dependency downloads are blocked. The standalone P04 production source was compiled with `javac` and its demo/race outputs were checked. The Spring Boot application and database/Redis integration tests are prepared in source form but need Maven and Docker to execute on your computer.

## Start infrastructure

```bash
docker compose up -d db replica payments redis
```

Wait for all four services to become healthy. First startup of `replica` performs `pg_basebackup` from `db`; later restarts reuse the data volume.

## Run the Spring Boot app

```bash
mvn test
mvn spring-boot:run
```

The API listens on `http://localhost:5080`.

## API quick checks

```bash
curl "http://localhost:5080/rooms/availability?checkIn=2026-11-12&checkOut=2026-11-14"
curl -i -X POST http://localhost:5080/reservations \
  -H "Content-Type: application/json" -H "Idempotency-Key: maya-r7-2026-11-12" \
  -d '{"guestName":"Maya","guestEmail":"maya@example.com","roomNumber":"R7","checkIn":"2026-11-12","checkOut":"2026-11-14"}'
curl "http://localhost:5080/stats"
curl -X DELETE "http://localhost:5080/reservations/RESERVATION_ID"
```

Use the same `Idempotency-Key` and same request body when retrying an uncertain POST. Reusing the key with a different body returns HTTP 409.

## Separate practice folders

Each practice has its own folder with relevant solution materials: [P01](P01/) (planning documents), [P02](P02/) (Python process lab), [P03](P03/), [P04](P04/), [P05](P05/), [P06](P06/), [P07](P07/), [P08](P08/), [P09](P09/), [P10](P10/), [P11](P11/), [P12](P12/), [P12b](P12b/) and [P12c](P12c/). The root project remains the integrated end-to-end application.

## Build each practice

Each folder has a Maven build entry point:
- P03: `cd P03; mvn clean test` (standalone Java 17 application and JUnit tests).
- P04: `cd P04; mvn clean test` (standalone Java 17 project).
- P05: `cd P05; mvn clean test` (standalone bounded-context contract project).
- P06–P12c: `cd P06` (or another practice folder) and run `mvn clean test`. These later practices extend the same application, so each folder's POM intentionally compiles the shared canonical source and test suite from `../src`; the folder-local files remain a focused teaching snapshot, not duplicated independent implementations.
- Full integrated build: run `mvn clean test` at repository root.

The P03 and P04 projects remain independent; P05 is a standalone contract-layer build; P06–P12c each have a working build entry point against the shared application source so they can be validated from their own folder without creating conflicting copies of the same application classes.

## Practice map

| Practice | Deliverables and implementation | Details |
|---|---|---|
| P01 | Project scope, customer actions, booking rules, quality concerns, context sketch, glossary, worked examples, peer-review improvement and individual reflection model | [P01/](P01/) |
| P02 | Parent/child process lab, PID observation, process lifecycle, user/kernel file-write trace, POSIX fork/exec/waitpid demo, EXIT_CODE 7-to-0 experiment, worksheet and runtime ADR | [P02/](P02/) |
| P04 | SOLID refactoring, interfaces, 8 characterization tests | `P04/` |
| P05 | S1–S6 quality scenarios, four bounded contexts, rule ownership | `docs/quality-scenarios.md`, `docs/contexts.md`, `diagrams/architecture.drawio` |
| P06 | Modular monolith, module contracts and architecture tests | `src/main/java/hotelbooking/`, `src/test/java/hotelbooking/architecture/`, ADR-001 |
| P07 | Capacity model, Spring Boot API, PostgreSQL persistence, OpenAPI | `docs/capacity.md`, `db/init.sql`, `docs/openapi.yaml` |
| P08 | Redis cache-aside, invalidation, counters and experiment plan | `AvailabilityCache.java`, `docs/cache-experiment.md`, ADR-002 |
| P09 | In-process lock, row lock, optimistic version and exclusion constraint | `JdbcReservationStore.java`, `db/init.sql`, ADR-003 |
| P10 | Bounded notification executor, backpressure, shutdown and metrics | `QueuedNotificationSender.java`, ADR-004 |
| P11 | Transactional idempotency-key claim and bounded retry helper | `IdempotentBookingService.java`, ADR-005 |
| P12 | Physical read replica, replication lag query, read-your-writes cookie and fallback | `AvailabilityReadService.java`, `ReadYourWrites.java`, ADR-006 |
| P12b | Two-phase commit, durable decision log, crash flag and recovery endpoint | `TwoPhaseCommitCoordinator.java`, `DistributedBookingService.java`, ADR-007 |
| P12c | Transactional outbox, Redis Stream, saga compensation and vector clocks | `Outbox*`, `BookingSagaService.java`, `VersionVector.java`, ADR-008 |

## Important design notes

1. P04 intentionally keeps its race demonstration unfixed. The final application applies P09 database protections.
2. P07/P09 use PostgreSQL as the source of truth. The exclusion constraint is the last line of defence against overlapping active stays.
3. P08 invalidates the availability cache after booking/cancellation. Cache TTL is 20 seconds as a fallback when Redis invalidation is unavailable.
4. P10's bounded worker queue demonstrates backpressure. The final P12c composition uses the transactional outbox as the durable notification path.
5. P11 claims the idempotency key and writes the reservation in the same primary-database transaction.
6. P12 routes ordinary reads to the replica but routes reads carrying a recent `hotel_last_write` cookie to the primary. Replica failure falls back to the primary.
7. P12b is a teaching implementation of PostgreSQL prepared transactions. Run only in this isolated lab: 2PC can block when the coordinator is unavailable. The durable COMMIT decision is written before phase-two commits.
8. P12c is at-least-once delivery. A real email provider should receive `eventId` as its idempotency key; the lab consumer persists event delivery status to demonstrate deduplication and recovery.

## Test count

The integrated source tree contains the current unit/architecture test suite; P03 also has its own five-test Maven suite and P04 its separate eight-test suite. Test methods present in source are not the same as tests executed: Maven and Docker were not available in the assembly environment, so these newly added Maven entry points have not been run here. Run `mvn clean test` from each practice folder and complete Docker-backed checks before claiming those checks are green.
