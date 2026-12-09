# P07 — Spring Boot API and PostgreSQL

**Build:** run `mvn clean test` from this folder. The P07 Maven entry point uses the canonical integrated source at `../src/main/java` and tests at `../src/test/java`; local P07 files are a curated snapshot of the API, persistence and schema work.

## Included
- REST controllers, reservation/room domain and PostgreSQL adapters.
- `src/main/resources/application.yml`: service configuration.
- `src/test/java/`: booking/date test snapshot.
- `db/init.sql`: PostgreSQL schema and constraints.
- `docs/openapi.yaml`: OpenAPI contract.
- `docs/api-check.md`: API verification checklist.
- `docs/capacity.md`: workload/capacity estimate.
- `docker-compose.yml`: local infrastructure.

Requirements: Java 21+, Maven 3.9+, Docker Compose.
