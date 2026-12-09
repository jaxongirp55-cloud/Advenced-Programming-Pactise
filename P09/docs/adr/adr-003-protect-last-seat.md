# ADR-003 — Enforce room overlap protection in PostgreSQL

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Use a room-row lock to serialize application writes and a PostgreSQL GiST exclusion constraint over room number and half-open date range for active HELD/CONFIRMED reservations.

## Consequences

In-process locks do not coordinate multiple application instances. Optimistic version checks require callers to handle conflicts. The database constraint is the final invariant; row locking is the normal coordination path.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
