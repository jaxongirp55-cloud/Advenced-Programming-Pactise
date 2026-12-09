# P05 — Hotel bounded contexts

## Words collected from R1–R6 and the application

Room, room number, room type, availability, stay, check-in, check-out, reservation, guest, booking, hold, confirmed, cancelled, payment, deposit, refund, notification, confirmation, outbox, idempotency key, read replica, saga, prepared transaction.

## Four contexts and their language

### Rooms
Owns the room catalogue and room identity (`roomNumber`, `roomType`, `active`). It answers which rooms exist and are enabled. It does not decide reservation overlap.

### Reservations
Owns guest stay dates, reservation status, availability rules and reservation lifecycle. A stay is half-open `[checkIn, checkOut)`. It owns R1–R5 and the reservation side of R6.

### Payments
Owns guest payment accounts, deposits, captured payments and refunds. `PAID` means money was captured; it does not mean a room is confirmed.

### Notifications
Owns delivery attempts, channels, notification payloads and delivery status. It receives a stable `NotificationMessage` contract and does not import reservation-domain classes.

## Same word, different meaning

| Word | Rooms | Reservations | Payments | Notifications |
|---|---|---|---|---|
| Room | Catalogue entry and physical room number | Resource assigned to a stay | No ownership | Only a display field in a message |
| Confirmed | Not used | Reservation lifecycle state | Not equivalent to a captured payment | Confirmation event to deliver |
| Cancel | Deactivate a catalogue entry (admin action) | Cancel a stay and release dates | Refund or reverse a captured deposit | Cancel/retract a pending notification where supported |
| Sent | Not used | Not a reservation state | Not a payment state | Delivery accepted by provider / consumer |

## Rule owners

| Rule | Owner | Reason |
|---|---|---|
| R1: available room search | Reservations (reads Rooms catalogue) | Availability depends on active stays and room identity |
| R2: create reservation | Reservations | Reservation lifecycle |
| R3: no overlapping active stay | Reservations + database constraint | Reservation invariant must hold under concurrent requests |
| R4: cancellation | Reservations | Changes reservation status |
| R5: view reservation | Reservations | Reservation read model |
| R6: confirmation intent after save | Notifications contract; Reservations owns booking commit | Booking durability must not depend on email transport |
| Deposit capture/refund | Payments | Financial ledger is a separate authority |
| Cache freshness | Reservations API boundary | Cache is derived from reservation state |

## Between contexts — messages and fields

- Rooms → Reservations: `RoomCatalogueEntry(roomNumber, roomType, active)`.
- Reservations → Notifications: `ReservationConfirmed(reservationId, guestName, email, roomNumber, checkIn, checkOut)`.
- Reservations → Payments: `DepositRequested(reservationId, guestId, amountCents)`; response: `PaymentResult(reservationId, paymentReference, status)`.
- Payments → Reservations: `DepositCaptured` or `DepositDeclined` with reservation ID and payment reference.
- Notifications → Operations: `NotificationDelivered(eventId, channel, deliveredAt)` or `NotificationFailed(eventId, reason, attempts)`.

## Context map

See `../diagrams/architecture.drawio`, page **Context map**. The map uses explicit event/API contracts rather than shared mutable entities. The Reservations context is the coordinator for guest booking flow; Payments remains authoritative for its own ledger, and Notifications is an independent delivery capability.
