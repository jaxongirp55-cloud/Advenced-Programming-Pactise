# ADR-005 — Claim idempotency keys in the booking transaction

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Require an Idempotency-Key on reservation creation. Hash the canonical request body, claim the key and persist the booking result in one primary-database transaction. Same key + same body returns the same reservation ID; same key + different body returns 409.

## Consequences

A process-local cache cannot protect retries across instances or restarts. A separate, non-transactional key store can be committed without the booking or vice versa.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
