# P09 — Booking Concurrency Protection

**Build:** run `mvn clean test` from this folder. This Maven entry point runs the canonical integrated Java application and test suite from `../src`; the P09 snapshot below shows the relevant locking and database-invariant deliverables.

## Included
- Reservation service/store and room locking implementation snapshot.
- `src/test/java/hotelbooking/reservations/`: booking/date test snapshot.
- `db/init.sql`: PostgreSQL overlap/exclusion constraint.
- `tools/p09-concurrency-strategies.md`: in-process lock, row lock, optimistic version and exclusion-constraint comparison.
- `docs/adr/adr-003-protect-last-seat.md`: database invariant decision.

The database protects against overlapping active reservations across application instances. An in-process lock alone is not sufficient.
