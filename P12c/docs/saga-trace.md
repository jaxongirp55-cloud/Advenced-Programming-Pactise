# P12c — Booking saga trace

## Forward path

`ROOM_HELD → PAYMENT_CAPTURED → COMPLETED`

1. Persist a temporary room hold.
2. Charge the deposit in the separate payments database.
3. Confirm the held reservation and persist the completed saga state.

## Compensation path

If payment is declined, release the room hold and mark the saga compensated. If confirmation fails after payment, refund the payment and release the hold. Compensation is a new business action, not a rollback of a single distributed ACID transaction.

## Recovery evidence to capture

Record saga ID, reservation ID, state transitions, payment reference, simulated failure point, compensation result and the final reservation/payment rows. A process crash between local commits requires an operator/recovery policy; do not claim automatic crash recovery unless it has been run and tested.
