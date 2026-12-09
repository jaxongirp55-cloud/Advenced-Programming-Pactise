# P09 — Booking Concurrency Protection

This folder groups P09's concurrency implementation and comparison evidence.

## Included
- `src/main/java/hotelbooking/reservations/internal/`: booking service and JDBC reservation store, including room-row locking.
- `src/test/java/hotelbooking/reservations/BookingServiceTest.java`: booking behaviour tests.
- `db/init.sql`: PostgreSQL overlap/exclusion constraint.
- `tools/p09-concurrency-strategies.md`: in-process lock, row lock, optimistic version and exclusion-constraint comparison.
- `docs/adr-003-protect-last-seat.md`: database invariant decision.

## Main outcome
The database protects against overlapping active reservations even when requests race across application instances. The in-process lock is only a single-JVM comparison.
