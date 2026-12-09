# P12c — Transactional outbox trace

## Failure being prevented

A service that commits a reservation and then sends an email directly can crash between those actions. The booking is saved but the confirmation is lost.

## Intended path

1. `BookingService` saves the reservation.
2. `OutboxNotificationSender` inserts `notification_outbox` in the same database transaction.
3. `OutboxRelay` publishes pending outbox events to Redis Stream `hotel:notifications`.
4. `OutboxStreamConsumer` records the event ID in `notification_deliveries` and simulates delivery.
5. A consumer that sees an already delivered event ID skips it. This makes the delivery path at-least-once with deduplication, not magical exactly-once delivery to an external email provider.

## Verification

Inspect `notification_outbox`, Redis stream entries and `notification_deliveries`. Simulate Redis being unavailable and confirm the outbox row remains pending with an incremented attempt count. Restore Redis and confirm it is eventually published. For a real provider, pass the outbox `eventId` as the provider's idempotency key.
