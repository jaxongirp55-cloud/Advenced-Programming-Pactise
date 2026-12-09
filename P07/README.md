# P07 — Spring Boot API and PostgreSQL

This folder groups the P07 REST API, persistence, schema and API-contract deliverables.

## Included
- `src/main/java/`: application entry point, REST controllers, reservation/room domain and PostgreSQL adapters.
- `src/main/resources/application.yml`: application and datasource configuration.
- `src/test/java/`: booking service and date-range tests.
- `db/init.sql`: PostgreSQL schema and constraints.
- `docs/openapi.yaml`: OpenAPI contract.
- `docs/api-check.md`: endpoint verification checklist.
- `docs/capacity.md`: transparent workload/capacity estimate.
- `docker-compose.yml`: local infrastructure configuration.

## Build
Some P07 classes depend on shared modules introduced by later practices. To compile and test the complete integrated application, run `mvn test` from the repository root. This folder is a curated P07 deliverable set, not an independent Maven module.
