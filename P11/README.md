# P11 — Idempotency and Retry

**Build:** run `mvn clean test` from this folder. Its Maven entry point builds the canonical integrated source and tests from `../src`; this folder contains the P11-focused implementation and example requests.

## Included
- `src/main/java/hotelbooking/reliability/`: request fingerprint, idempotent booking and bounded retry snapshot.
- `src/test/java/hotelbooking/reliability/`: fingerprint and retry tests.
- `docs/requests/`: sample request bodies.
- `docs/adr/adr-005-idempotency.md`: design decision.

The same key and body return the same booking result; reusing a key with a different body is rejected. Retries are bounded.
