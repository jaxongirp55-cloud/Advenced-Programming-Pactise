# P10 — Bounded Notification Queue

This folder contains the P10 queue, overload handling and burst-driver evidence.

## Included
- `src/main/java/hotelbooking/notifications/`: notification contracts and email/queued sender implementations.
- `src/main/java/hotelbooking/api/NotificationStatsController.java` and `stats/Stats.java`: operational counters.
- `src/test/java/hotelbooking/notifications/BoundedQueueTest.java`: queue capacity/backpressure tests.
- `tools/Burst.java`: local burst/saturation driver.
- `docs/adr-004-notification-concurrency.md`: design decision.

## Main outcome
Notification work runs through a finite-capacity queue. Overload is visible through backpressure instead of allowing an unbounded queue to consume memory.
