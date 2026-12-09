# ADR-008 — Use outbox, saga compensation and version vectors across system boundaries

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Write notification intent to an outbox in the reservation transaction, relay it to Redis Streams and deduplicate by event ID. Coordinate booking/payment steps as a saga with explicit compensation. Use version vectors to expose concurrent front-desk edits.

## Consequences

Direct email after commit can lose a message. A cross-database transaction is not always suitable for long-running workflows. Last-write-wins would silently erase concurrent edits; vector clocks expose concurrency for explicit resolution.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
