# Advanced Programming Practices Portfolio P01–P14

A progressive portfolio for Advanced Programming Practices. P01 contains project-baseline planning and peer-review evidence; P02 contains the operating-system process lab in Python; P03–P14 build and extend the hotel-booking application in Java/Spring Boot.

## What is included

- `P01/` and `P02/` — planning documents and Python process lab.
- `P03/`–`P12c/` — progressive Java practice snapshots.
- `src/main/java/` — integrated modular-monolith implementation: Rooms, Reservations, Payments, Notifications, API, caching, read routing, idempotency, 2PC, saga, outbox and version vectors.
- `src/test/java/` — unit, module-boundary and architecture tests, including P14 table ownership rules.
- `db/` + `docker-compose.yml` — PostgreSQL primary, physical read replica, separate payments database and Redis broker.
- `docs/` — quality scenarios S1–S7, service boundaries, P13 scorecard, ADR-009, P14 clean-module notes, and earlier practice evidence.
- `diagrams/architecture.drawio` — context map, P14 Modules view and P13 Service boundaries view.
- `tools/` — concurrency and queue experiment helpers.

## Requirements

- Java 21+ and Maven 3.9+
- Docker Desktop with Docker Compose for database/Redis-backed practices
- Python 3.10+ for the P02 standard-library lab

## Start infrastructure and run the integrated build

```bash
docker compose up -d --wait
mvn clean test
mvn spring-boot:run
```

The API listens on `http://localhost:5080`. Do not use `docker compose down -v` if you need to preserve your local database volumes.

## Run the P14 schema migration

For an existing local database:

```bash
psql -U hotel -d hotel -f db/move-emails.sql
```

For a fresh database, `db/init.sql` creates the Notifications schema and tables during initialization. The migration is safe to re-run.

## Verify P14

```bash
mvn clean test
docker compose up -d --wait
docker exec -it hotel-db psql -U hotel -d hotel -c "\\dt notifications.*"
```

Book a test reservation through the API and inspect `notification_outbox`, Redis stream `hotel:notifications`, `notifications.notification_deliveries` and `notifications.emails`. The final P14 target is 50 green checks; do not claim this target until the local Maven test run confirms it.

## Practice map

| Practice | Focus | Main evidence |
|---|---|---|
| P01–P02 | Planning and operating-system processes | `P01/`, `P02/` |
| P03–P04 | Java basics, refactoring and characterization tests | `P03/`, `P04/` |
| P05 | Bounded contexts and quality scenarios | `docs/contexts.md`, `docs/quality-scenarios.md` |
| P06 | Modular monolith and architecture boundaries | `src/main/java/hotelbooking/`, `src/test/java/hotelbooking/architecture/` |
| P07–P09 | API, persistence, caching and concurrency | `db/`, `docs/`, source modules |
| P10–P11 | Bounded notification queue and idempotent retries | `notifications/`, `reliability/` |
| P12–P12c | Read replicas, 2PC, outbox, saga and version vectors | `P12/`, `P12b/`, `P12c/` |
| P13 | Service-boundary analysis and ADR-009 | `docs/service-boundaries.md`, `docs/scorecard.md`, `docs/adr-009-stay-one-app.md` |
| P14 | Notifications clean module and table-ownership test | `docs/clean-module.md`, `db/move-emails.sql`, `hotelbooking.broker`, `TableOwnershipTest` |

## Verification boundary

Source files, SQL migrations, documentation and test code are committed as P13/P14 work. A green test count or successful Docker-backed booking/email flow is not claimed until it is run in the local Java 21 + Maven + Docker environment.
