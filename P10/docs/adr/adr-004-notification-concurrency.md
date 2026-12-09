# ADR-004 — Use a bounded worker for email work

- Status: Accepted for this teaching portfolio
- Date: 2026-12-09

## Context

The hotel-booking application is being evolved from a small in-memory booking example into a modular, database-backed system. Each practice introduces one quality concern while preserving earlier invariants.

## Decision

Move slow confirmation work out of the request path using a finite-capacity executor queue. Expose accepted, delivered and rejected counters; reject or backpressure work once capacity is exhausted; shut down gracefully.

## Consequences

An unbounded queue risks memory exhaustion. Running email synchronously increases request latency. The final durable P12c path is transactional outbox plus relay; the bounded queue remains the P10 concurrency exercise.

## Verification

Run the focused unit tests, the full Maven test suite, and the Docker-backed manual checks listed in `../api-check.md`. Record actual output before claiming the behaviour was validated in an environment.
