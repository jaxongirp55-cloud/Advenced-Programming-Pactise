# P03 design notes

## Why design before code

Low-level design decides which classes exist (Guest, Room, Reservation, and others), what information each one keeps, which methods it has, and which class calls which. The decisions are drawn as UML diagrams before code is typed.

The room-overlap check is written once in DateRange.overlaps. The store and booking service call that rule rather than repeating date comparisons.

Design is cheap to change in a diagram and expensive to change in code.

## Where the methods live

- Reservation.cancel() lives in Reservation because cancelling changes the reservation's own status, and only that reservation knows its status.
- ReservationStore.hasOverlap(room, stay) lives in ReservationStore because only the store can see all reservations.
- DateRange.overlaps(other) lives in DateRange because it needs only the two date ranges.
- Reservation.blocks(room, stay) lives in Reservation because it knows its own status, room and dates.
- BookingService.reserve(guest, room, stay) lives in BookingService because it runs the steps in order: check, save, email and answer.
- BookingService.findFreeRooms(stay), cancel(id) and viewBooking(id) provide the application operations.

## Activity traces

Each decision in the booking activity corresponds to an if in BookingService.reserve: first, check that check-out is after check-in; second, check whether a confirmed reservation shares a night.

1. Omar, R7, 13–15 November, when Maya already has R7 for 12–14: the dates are valid, but the stays share the night of the 13th. The request ends at Unavailable and nothing is saved.
2. Nora, R7, 14–16 November: the dates are valid and Maya's stay ends on the 14th. Check-out is excluded, so no night is shared. The reservation is saved as Confirmed, an email confirmation is counted, and the result is Accepted R102.
3. Omar, R8, 15–15 November: check-out is not after check-in. The request ends at InvalidDates and nothing is saved.

## Prediction

Before running the program, the prediction was that Nora asking for R7 on 14–16 November would receive Accepted R102. Maya's R7 stay ends on the 14th, which is not an occupied night. Maya already used R101, so the next id is R102.

Actual output: Nora books R7 14-16 Nov: Accepted R102. The prediction was correct.

## The race

Prediction: when Maya and Omar book R7 for 12–14 November at the same moment, R7 will end up with two Confirmed reservations.

Actual output of java HotelBooking.java --race:

Maya and Omar both book R7 for 12-14 Nov at the same moment...
Maya: Accepted R101
Omar: Accepted R102
Confirmed reservations for R7 on 12-14 Nov: 2
Double booking! Both requests checked before either one saved.

Two users can both check availability before either reservation is saved. The race demo pauses after the check and before saving. Maya's request checks an empty store; Omar checks before Maya has saved. Maya then saves R101 and Omar saves R102, using an availability answer that has become stale.

The race appears between store.hasOverlap(room, stay) (the check) and store.save(reservation) (the act). Another request can change the answer in the gap. Because the outcome depends on timing, it is a race condition.

| Time | Maya's request | Omar's request | Reservations in the store |
|---|---|---|---|
| 0.0 s | Checks R7: nobody there | — | none |
| 0.1 s | Waiting | Checks R7: nobody there | none |
| 0.5 s | Saves R101 → Accepted | Waiting | R101 |
| 0.6 s | — | Saves R102 → Accepted | R101 and R102 for same room and nights |

## Not fixed in P03 — on purpose

A lock in the code would only help while the app runs as one program on one computer. The proper fix, with database locks and constraints, belongs to P09 after the app has a database. P03 intentionally demonstrates the race so the later database fix has a clear problem to solve.
