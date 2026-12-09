# P12c — Outbox, Saga and Version Vectors

This folder contains the final distributed-workflow and concurrent-edit exercises.

## Included
- `src/main/java/hotelbooking/notifications/internal/`: outbox sender, relay and Redis Stream consumer.
- `src/main/java/hotelbooking/saga/BookingSagaService.java`: forward and compensation workflow.
- `src/main/java/hotelbooking/reliability/VersionVector.java` and `FrontDeskEditService.java`: causal version tracking and concurrent edit handling.
- `src/main/java/hotelbooking/api/FrontDeskController.java`: front-desk edit API.
- `src/test/java/hotelbooking/reliability/VersionVectorTest.java`: version-vector tests.
- `docs/outbox-trace.md`, `docs/saga-trace.md`, `docs/clash-report.md`: workflow traces and conflict report.
- `docs/adr-008-outbox-saga-version-vectors.md`: design decision.

## Main outcome
Booking and notification intent commit together through the outbox; saga compensation coordinates payment/booking steps; version vectors expose concurrent updates for explicit resolution.
