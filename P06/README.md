# P06 — Modular Monolith

**Build:** run `mvn clean test` from this folder. This Maven entry point compiles the canonical integrated application from `../src/main/java` and tests from `../src/test/java`. It builds the same modular monolith as the repository root, while this folder contains the P06-focused source snapshot and evidence.

## Included
- `src/main/java/hotelbooking/`: Rooms, Reservations, Payments and Notifications module snapshot.
- `src/test/java/hotelbooking/architecture/ArchitectureBoundariesTest.java`: P06 architecture boundary tests.
- `docs/adr/adr-001-modular-monolith.md`: architecture decision.
- `diagrams/architecture.drawio`: editable module/context diagram.

The application remains one Spring Boot process with explicit module boundaries, not a microservice split.
