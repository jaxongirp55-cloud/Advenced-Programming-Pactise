# P05 — Bounded Contexts and Quality Scenarios

**Build:** run `mvn clean test` from this folder. This is a small standalone Java 17 Maven project that compiles the bounded-context API and domain contracts included under `src/main/java`.

## Included
- `src/main/java/`: Rooms, Reservations, Payments and Notifications API contracts and domain types.
- `docs/contexts.md`: context definitions, vocabulary, rule ownership and contracts.
- `docs/quality-scenarios.md`: measurable S1–S6 scenarios.
- `docs/requirements.md`: booking requirements and cross-practice invariants.
- `diagrams/architecture.drawio`: editable context/module diagram.

The integrated Spring Boot application is at the repository root. P05 isolates the bounded-context contract layer.
