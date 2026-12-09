# P05 — Bounded Contexts and Quality Scenarios

This folder contains the P05 deliverables separated from the integrated project.

## Included
- `docs/contexts.md`: Rooms, Reservations, Payments and Notifications context definitions, vocabulary, rule ownership and contracts.
- `docs/quality-scenarios.md`: stakeholder concerns and measurable S1–S6 scenarios.
- `docs/requirements.md`: booking requirements and cross-practice invariants.
- `diagrams/architecture.drawio`: editable context map and module view.
- `src/main/java/`: public API contracts and domain types used to define each bounded context.

## Main outcome
Each business rule has one owning context; other contexts communicate through explicit contracts rather than shared mutable entities.

The full integrated application remains at the repository root. This folder is the P05-specific deliverable set, not a separate Spring Boot build.
