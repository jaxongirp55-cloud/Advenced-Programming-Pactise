# P12b — Two-Phase Commit

This folder contains the isolated two-database transaction exercise.

## Included
- `src/main/java/hotelbooking/reliability/`: Participant, PostgresParticipant, TwoPhaseCommitCoordinator and DistributedBookingService.
- `src/main/java/hotelbooking/payments/`: payment contract and PostgreSQL implementation.
- `src/main/java/hotelbooking/api/DistributedBookingController.java`: booking and recovery endpoints.
- `src/test/java/hotelbooking/reliability/TwoPhaseCommitCoordinatorTest.java`: coordinator tests.
- `db/payments.sql`, `docs/two-databases.md`, `docs/two-phase-cost.md`: database setup, transaction trace and cost worksheet.
- `docs/adr-007-two-phase-commit.md`: design decision.

## Main outcome
Both participants prepare before the coordinator records a durable commit/abort decision. This is an isolated teaching lab: prepared transactions can hold locks if recovery is delayed.
