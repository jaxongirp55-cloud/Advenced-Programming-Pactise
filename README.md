# Advanced Programming Practices — P04 to P12c

Java implementation portfolio for the Advanced Programming Practices exercises.

## Project structure

- `P04/` — standalone Java booking refactor, interfaces, behaviour and JUnit tests.
- `src/main/java/` — Spring Boot modular hotel booking application and reliability patterns.
- `src/test/java/` — unit tests, architecture boundary tests, queue/backpressure tests and distributed-systems tests.
- `db/` — PostgreSQL initialization, payments database and read-replica scripts.
- `docker-compose.yml` — PostgreSQL primary/replica, payments database and Redis services.
- `docs/` — requirements, contexts, quality scenarios, design notes, ADR-001…ADR-008, OpenAPI and experiment traces.
- `diagrams/architecture.drawio` — editable architecture diagram.
- `tools/` — P09 concurrency strategy notes and P10 burst driver.

## Requirements

- Java 21+
- Maven 3.9+
- Docker Desktop with Docker Compose

## Run

```bash
docker compose up -d db replica payments redis
mvn test
mvn spring-boot:run
```

The API listens on `http://localhost:5080`.

See the detailed instructions in this repository's project `README.md` and `docs/`.
