# P11 — Idempotency and Retry

This folder groups the idempotency-key and bounded-retry implementation.

## Included
- `src/main/java/hotelbooking/reliability/IdempotencyRequestFingerprint.java`
- `src/main/java/hotelbooking/reliability/IdempotentBookingService.java`
- `src/main/java/hotelbooking/reliability/RetryClient.java`
- `src/main/java/hotelbooking/api/ReservationController.java`: API integration for the idempotency key.
- `src/test/java/hotelbooking/reliability/`: fingerprint and retry tests.
- `docs/requests/`: sample request bodies.
- `docs/adr-005-idempotency.md`: design decision.

## Main outcome
The same key and same request body return the same booking result; reusing a key with a different body is rejected. Retries are bounded.
