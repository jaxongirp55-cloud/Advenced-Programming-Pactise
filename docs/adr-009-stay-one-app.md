# ADR-009 — Keep one deployable application; enforce Notifications as a clean module

- Status: Accepted for the current portfolio stage
- Date: 2026-12-21

## Context

The hotel-booking application already has module packages for Rooms, Reservations, Payments and Notifications. P12c adds a durable reservation outbox and Redis Stream consumer. Before P14, the outbox writer and relay sat inside Notifications, while the outbox table lived beside reservation data. This inverted ownership: Notifications implementation code wrote a Reservations-owned table.

P13 compares the modular monolith with extracting Payments or Notifications. The current system already uses asynchronous outbox delivery, and the repository does not yet demonstrate a need for independent notification deployment. Extracting a service now would add network, deployment, observability, event-versioning and recovery costs before those benefits are required.

## Decision

Keep one Spring Boot deployable application. Keep Notifications as a strict module with a public contract and a separately owned PostgreSQL schema. Move outbox writing and relaying to Reservations, because the outbox is written with a reservation transaction. Place the Redis Stream client in a shared broker adapter. Notifications consumes the event and is the only module permitted to access `notifications.*`.

## Consequences

- Reservation and outbox intent remain in the same hotel database transaction.
- Notifications owns its email and delivery records; other modules cannot query or mutate them.
- The module boundary is enforced by an architecture test rather than convention alone.
- Notifications cannot be released independently yet; all modules still share one application deployment.
- Redis, PostgreSQL and event delivery remain failure boundaries that require operational checks.

## Rejected

- Extract Notifications immediately: useful future independence, but disproportionate operational overhead before an independent release or scaling requirement is observed.
- Extract Payments now: it offers stronger isolation but increases distributed transaction and reconciliation complexity, while the existing participant boundary is sufficient for this practice.

## What would change our mind

Revisit this decision when at least one measurable trigger is met: (1) Notifications needs a release cadence different from the booking application for three consecutive releases; (2) notification workload requires independent scaling and cannot meet its SLO within the shared process; or (3) notification incidents repeatedly degrade booking availability despite the durable outbox and bounded consumer. Record the evidence and update this ADR rather than extracting on assumption.
