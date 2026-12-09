# P06 — Modular Monolith

This folder contains the module implementation and boundary evidence for P06.

## Included
- `src/main/java/hotelbooking/`: Rooms, Reservations, Payments and Notifications module code, including public APIs, domain types and internal adapters.
- `src/test/java/hotelbooking/architecture/ArchitectureBoundariesTest.java`: architecture rule tests.
- `docs/adr/adr-001-modular-monolith.md`: accepted architecture decision.
- `diagrams/architecture.drawio`: editable module/context diagram.

## Main outcome
The application is deployed as one Spring Boot process while module ownership and allowed dependencies are explicit. This is a modular monolith, not a microservice split.

The integrated build stays at the repository root; this folder is a practice-specific source and evidence snapshot.
