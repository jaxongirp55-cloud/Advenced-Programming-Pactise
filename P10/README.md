# P10 — Bounded Notification Queue

**Build:** run `mvn clean test` from this folder. The Maven entry point compiles the canonical integrated source and test suite from `../src`, including the bounded queue and its deterministic backpressure test.

## Included
- `src/main/java/hotelbooking/notifications/`: notification contracts and bounded queue snapshot.
- `src/test/java/hotelbooking/notifications/BoundedQueueTest.java`: queue capacity/backpressure tests.
- `tools/Burst.java`: local burst/saturation driver.
- `docs/adr/adr-004-notification-concurrency.md`: design decision.

Notification work uses a finite-capacity queue. Overload is visible as backpressure rather than an unbounded queue consuming memory.
