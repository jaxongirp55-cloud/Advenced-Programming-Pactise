# P03 design notes

## Why design before code

Low-level design decides which classes exist (Guest, Room, Reservation, …), what information each one keeps, which methods it has, and which class calls which. We draw these decisions as UML diagrams, before typing the code.

Example: the "is the room already booked?" check is written once, in `DateRange.Overlaps()`. The website and the reception desk both call that one method. If the hotel changes a rule (for example, one empty day after each guest for cleaning), we edit one method and both screens follow it. Without a design, the same check is typed twice, and sooner or later the two copies stop matching.

Design is cheap to change in a diagram and expensive to change in code.

## Where the methods live

- `Cancel()` lives in **Reservation**, because cancelling changes the reservation's own status, and only the reservation knows its own status.
- `HasOverlap(room, stay)` lives in **ReservationStore**, because only the store can see all the reservations.

The other methods follow the same idea: `Overlaps(other)` is in DateRange (it needs only its own two dates), `Blocks(room, stay)` is in Reservation (it knows its own status, room and dates), and `Reserve(guest, room, stay)` is in BookingService (it runs the steps in order: check, save, email, answer).

## Activity traces

Each diamond is one `if` at the top of `Reserve`: first "Check-out after check-in?", then "A Confirmed booking shares a night?".

1. **Omar, R7, 13–15 November** (Maya already has R7 for 12–14).
   Diamond 1: check-out after check-in? Yes. Diamond 2: does a Confirmed booking share a night? Yes, the night of the 13th. The request ends at "Unavailable · save nothing". Result: **Unavailable**.
2. **Nora, R7, 14–16 November.**
   Diamond 1: Yes. Diamond 2: No, because Maya's stay ends on the 14th and the check-out day is excluded, so no night is shared. The reservation is saved as Confirmed, the confirmation email is sent, and the request ends at "Accepted + reservation id". Result: **Accepted** (R102).
3. **Omar, R8, 15–15 November.**
   Diamond 1: check-out after check-in? No, 15 is not after 15. The request ends at "InvalidDates · save nothing" and never reaches diamond 2. Result: **InvalidDates**.

## Prediction

Before running the program I predicted: Nora asks for R7 on 14–16 November and gets **Accepted R102**. Maya's R7 stay ends on the 14th (check-out day, not a night), so there is no shared night. R101 is already used by Maya, so the next id is R102.

Actual output of the demo: `Nora books R7 14-16 Nov: Accepted R102`. The prediction was correct.

## The race

**Prediction:** when Maya and Omar book R7 for 12–14 November at the same moment, R7 will end up with **2** Confirmed reservations (not 1).

**Actual output** of `java HotelBooking.java --race`:

```text
Maya and Omar both book R7 for 12-14 Nov at the same moment...
Maya: Accepted R101
Omar: Accepted R102
Confirmed reservations for R7 on 12-14 Nov: 2
Double booking! Both requests checked before either one saved.
```

**What happened.** Two users can both check availability before either reservation is saved. Maya's request checks `HasOverlap` at 0.0 s and sees an empty store. In the race demo each request then waits half a second before saving. Omar's request checks at 0.1 s, and Maya has not saved yet, so his check also says "free". Maya saves R101 at 0.5 s and Omar saves R102 at 0.6 s, trusting an answer that is already out of date. The result is double booking: two Confirmed reservations for the same room and the same nights, and requirement R3 is broken.

**Where the problem appears.** It appears between two calls inside `Reserve`: `store.hasOverlap(room, stay)` (the check) and `store.save(reservation)` (the act). This is "check, then act": another request can change the answer in the gap. Because the outcome depends on timing, it is called a race condition.

| Time | Maya's request | Omar's request | Reservations in the store |
| --- | --- | --- | --- |
| 0.0 s | Checks R7: nobody there | — | none |
| 0.1 s | Waiting | Checks R7: nobody there | none |
| 0.5 s | Saves R101 → Accepted | Waiting | R101 |
| 0.6 s | — | Saves R102 → Accepted | R101 and R102, same room, same nights |

**Not fixed in P03 — on purpose.** A lock in the code would only help while the app runs as one program on one computer. The proper fix, with database locks and constraints, belongs to P09, after the app has a database.


# P04 design notes

## Refactoring

Refactoring changes the internal organisation of code while preserving the app's externally visible booking behaviour.

Must stay the same:
- All six characterization tests for the P03 behaviour pass.
- The normal demo prints the same nine lines as P03.
- The race demo still demonstrates `Double booking!`; P04 does not fix the race condition.

## SOLID: what our code breaks

- **D — Dependency inversion:** P03 `BookingService` depended directly on `ReservationStore`. Replacing the in-memory list with a database would require editing the service.
- **D and O — Dependency inversion / Open-closed:** P03 `BookingService` depended directly on `EmailSender`. Adding SMS required changing its constructor and `Reserve()` method.
- **D — Dependency inversion:** tests could not inject a fake sender, so a notification failure was difficult to simulate.
- **S — Single responsibility:** all P03 classes were in one source file, making responsibilities harder to locate and maintain.
- The deliberate pause inside `Reserve()` remains for the race demonstration. It is a known teaching/demo limitation, not fixed in P04.

## Target design: interfaces

`BookingService` depends on two abstractions:
- `ReservationStore` — the storage contract (`count`, `hasOverlap`, `save`, `find`, `countConfirmed`).
- `NotificationSender` — the notification contract (`sendConfirmation`).

Concrete implementations:
- `InMemoryReservationStore` implements `ReservationStore`.
- `EmailNotificationSender` implements `NotificationSender`.
- `SmsNotificationSender` implements `NotificationSender`.
- `FakeNotificationSender` is implemented in the test source and can simulate a failed notification.

`Main` is the composition point: it chooses the in-memory store and email sender and passes them into `BookingService`. The booking rules do not know which concrete implementations are supplied.

## P04 proof

- The eight JUnit tests pass with `mvn test`.
- The first six tests preserve P03 behaviour: free-room booking, overlapping-stay refusal, adjacent stay acceptance, invalid dates, cancellation, and one confirmation per accepted booking.
- The seventh test proves that a failed notification does not remove the saved booking (R6).
- The eighth test proves that SMS can be selected without editing `BookingService`.
- The normal demo retains the P03 nine-line output.
- The race demo still prints `Double booking!`, as required: P04 is a refactoring and does not change that behaviour.
