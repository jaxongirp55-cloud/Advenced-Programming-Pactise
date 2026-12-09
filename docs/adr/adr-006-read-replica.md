# ADR-006 — Route ordinary availability reads to a physical replica

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Use a PostgreSQL physical standby for ordinary reads. A short-lived HttpOnly cookie records a recent write and routes that browser’s immediate follow-up reads to primary. Replica errors fall back to primary.

## Consequences

Replica reads improve read scaling but may lag. Read-your-writes is preserved for recent writes; this is not full linearizability for every client or cross-device session.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
