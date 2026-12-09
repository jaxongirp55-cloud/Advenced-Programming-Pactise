# Requirements: hotel booking app, version 1

Version 1 keeps all reservations in memory. Not in version 1: prices, payments, invoices, logins, housekeeping.

**The date rule.** A stay is a half-open range: the check-in day counts, the check-out day does not. Two stays share a night when `checkIn < other.checkOut && other.checkIn < checkOut`.

All proof lines below come from `java HotelBooking.java` (the normal demo).

## R1 · Search
A guest or receptionist can list the rooms that are free for given dates.

Check: empty hotel, 12–14 November → R7, R8.

Proof: `Free rooms 12-14 Nov: R7, R8`

## R2 · Book
A guest or receptionist can book a free room. The app answers with a reservation id.

Check: Maya books R7 for 12–14 November → Accepted R101.

Proof: `Maya books R7 12-14 Nov: Accepted R101`

## R3 · No clash
A room never has two Confirmed bookings on the same night. Check-out must be after check-in.

Check: Omar asks for R7 on 13–15 → Unavailable. 15–15 → InvalidDates.

Proof: `Omar books R7 13-15 Nov: Unavailable`
Proof: `Omar books R8 15-15 Nov: InvalidDates`

More examples:

1. Maya R7 12–14 (already booked) → Confirmed (nights of the 12th and 13th).
2. Omar R7 13–15 → Unavailable (night of the 13th is shared with Maya).
   Proof: `Omar books R7 13-15 Nov: Unavailable`
3. Nora R7 14–16 → Accepted (no shared night; check-out day 14 is free).
   Proof: `Nora books R7 14-16 Nov: Accepted R102`
4. R8 is already booked for 20–22 November. A request for R8 on 22–24 November → Accepted (the 22nd is Check-out day for the first guest, so no night is shared: `22 < 22` is false).
5. Same R8 booking 20–22. A request for R8 on 21–23 November → Unavailable (the night of the 21st is shared).

Examples 4 and 5 are my own R8 examples; the demo does not print them. They follow directly from the overlap rule and were checked separately (see the verification report in the README).

## R4 · Cancel
A booking can be cancelled. It is kept as Cancelled and no longer blocks the room.

Check: Maya cancels R101 → R7 is free again for 12–14.

Proof: `Maya cancels R101: True`, followed by `Free rooms 12-14 Nov: R7, R8`

## R5 · View
A booking can be looked up by its id.

Check: after Maya books R7 for 12–14 November, call `service.viewBooking("R101")`. It returns the reservation with Maya, R7, the requested dates and `CONFIRMED`. Calling `service.viewBooking("missing-id")` returns `null`.

Proof: `BookingService.viewBooking(id)` delegates to `ReservationStore.find(id)` and returns the matching `Reservation`; `Reservation.toString()` displays its id, guest, room, dates and status. The nine-line normal demo output remains unchanged as required.


## R6 · Notification failure does not lose a booking

A booking is saved before a confirmation notification is sent. If the notification sender fails, the booking remains accepted and stored; the result records that the notification failed.

Check: a fake notification sender throws an exception while Maya books R7 for 12–14 November.

Expected: `Accepted R101`, notificationFailed is true, and the store contains one reservation.

Proof: `BookingServiceTests.a_failed_confirmation_keeps_the_booking`.
