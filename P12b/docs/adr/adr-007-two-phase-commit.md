# ADR-007 — Use two-phase commit for the isolated hotel/payments lab

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Coordinate the hotel and payments PostgreSQL databases with prepared transactions. Write a durable COMMIT/ABORT decision before phase two, and recover prepared participants from that decision after coordinator failure.

## Consequences

2PC offers atomic decision semantics but can block while prepared transactions await a coordinator. A saga is more available but uses compensating business actions rather than one atomic commit. Use this 2PC example only in an isolated lab.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
