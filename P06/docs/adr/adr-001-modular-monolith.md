# ADR-001 — Adopt a modular monolith

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

We deploy one Spring Boot application but enforce Rooms, Reservations, Payments and Notifications as modules with public contracts. This keeps operational deployment simple while making business ownership and dependency rules explicit. ArchUnit checks prohibit forbidden cross-module dependencies.

## Consequences

Independent microservices were rejected because the workload and team do not justify separate deployment, distributed tracing and network failure overhead at this stage. A single unstructured package was rejected because it permits accidental coupling.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
