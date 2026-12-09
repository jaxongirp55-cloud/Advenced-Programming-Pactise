# P12c — Outbox, Saga and Version Vectors

**Build:** run `mvn clean test` from this folder. This Maven entry point compiles the canonical integrated source and test suite from `../src`; the folder below contains P12c's focused implementation and evidence snapshot.

## Included
- Outbox sender, relay and Redis Stream consumer.
- Saga booking workflow and compensations.
- Version vector and front-desk concurrent edit handling.
- `src/test/java/hotelbooking/reliability/VersionVectorTest.java`.
- `docs/outbox-trace.md`, `docs/saga-trace.md`, `docs/clash-report.md`.
- `docs/adr/adr-008-outbox-saga-version-vectors.md`.

Outbox provides durable event intent, saga coordinates local transactions with compensations, and version vectors expose concurrent updates for explicit resolution.
