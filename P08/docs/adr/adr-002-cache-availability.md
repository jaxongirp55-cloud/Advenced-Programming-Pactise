# ADR-002 — Cache room availability with Redis cache-aside

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Availability is read-heavy. The application reads Redis first and queries PostgreSQL on a cache miss. Successful reservations and cancellations invalidate availability entries; a short TTL bounds stale results if invalidation is missed.

## Consequences

Cache-aside reduces repeated database work but introduces invalidation complexity and stale-read risk. PostgreSQL remains the source of truth. The cache may be unavailable without losing reservations.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
