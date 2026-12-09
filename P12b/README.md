# P12b — Two-Phase Commit

**Build:** run `mvn clean test` from this folder. Its Maven entry point compiles the canonical integrated source and test suite from `../src`; the folder below contains the P12b participant/coordinator and database evidence snapshot.

## Included
- Participant, PostgreSQL participant, coordinator and distributed booking service.
- Payments API and PostgreSQL implementation.
- `src/test/java/hotelbooking/reliability/TwoPhaseCommitCoordinatorTest.java`: coordinator tests.
- `db/payments.sql`, `docs/two-databases.md`, `docs/two-phase-cost.md`: database setup and transaction trace.
- `docs/adr/adr-007-two-phase-commit.md`: design decision.

This is a teaching implementation: prepared transactions can hold locks if recovery is delayed.
