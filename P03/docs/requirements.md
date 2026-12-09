# Requirements: hotel booking app, version 1

Version 1 keeps all reservations in memory. Not in version 1: prices, payments, invoices, logins, housekeeping.

## Date rule

A stay is a half-open range: the check-in day counts, the check-out day does not. Two stays share a night when:

checkIn < other.checkOut AND other.checkIn < checkOut

All proof lines below come from the normal P03 Java demo unless the check says otherwise.

## R1 · Search

A guest or receptionist can list the rooms that are free for given dates.

Check: empty hotel, 12–14 November → R7, R8.

Proof: Free rooms 12-14 Nov: R7, R8

## R2 · Book

A guest or receptionist can book a free room. The app answers with a reservation id.

Check: Maya books R7 for 12–14 November → Accepted R101.

Proof: Maya books R7 12-14 Nov: Accepted R101

## R3 · No clash

A room never has two Confirmed bookings on the same night. Check-out must be after check-in.

Checks:
- Omar asks for R7 on 13–15 November while Maya has R7 for 12–14 → Unavailable.
- Nora asks for R7 on 14–16 November → Accepted because the check-out day is excluded and no night is shared.
- Omar asks for R8 on 15–15 November → InvalidDates.
- If R8 is booked for 20–22 November, a request for 22–24 November → Accepted because the first stay's check-out date is not an occupied night.
- With the same R8 booking 20–22, a request for 21–23 November → Unavailable because the night of the 21st is shared.

Proof:
- Omar books R7 13-15 Nov: Unavailable
- Nora books R7 14-16 Nov: Accepted R102
- Omar books R8 15-15 Nov: InvalidDates

The two R8 examples are also covered by P03Verification.java.

## R4 · Cancel

A booking can be cancelled. It is kept as Cancelled and no longer blocks the room.

Check: Maya cancels R101 → R7 is free again for 12–14 November.

Proof: Maya cancels R101: True, followed by Free rooms 12-14 Nov: R7, R8

## R5 · View

A booking can be looked up by its id.

Check: after Maya books R7 for 12–14 November, call BookingService.viewBooking("R101"). It returns the reservation with Maya, R7, the requested dates and CONFIRMED. Calling viewBooking("missing-id") returns null.

Proof: BookingService.viewBooking(id) delegates to ReservationStore.find(id) and returns the matching Reservation; Reservation.toString() displays its id, guest, room, dates and status.

## Out of scope for P03

The program has in-memory storage only. It does not implement persistent storage, payments, prices, invoices, authentication, housekeeping, a REST API or Spring Boot.

## Intentional race condition

The --race demo deliberately shows both requests being accepted for the same room and nights. That demonstrates the check-then-act race between the overlap check and save. Do not fix this in P03; database-level protection is a later practice (P09).
