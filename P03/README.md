# P03 — Hotel Booking, First Version (Java)

P03 is the first, deliberately simple version of the hotel-booking application. The application code remains in **one Java file**, stores reservations **in memory**, and has no Spring Boot, database, REST API or external library.

## Included deliverables

- `HotelBooking.java` — runnable application and domain model.
- `docs/requirements.md` — R1–R5, checks, proof lines and half-open date rule.
- `docs/design-notes.md` — design rationale, method ownership, activity traces, prediction and race analysis.
- `tests/P03Verification.java` — dependency-free regression checks for R1–R5, date boundaries and the intentionally demonstrated race.
- `verify.ps1` — Windows PowerShell verification runner.
- `P03-Java-Project.zip` — complete portable package, including the editable five-page `docs/diagrams.drawio`.

## Requirements implemented

| Requirement | Behaviour |
|---|---|
| R1 — Search | List rooms available for the requested stay. |
| R2 — Book | Book a free room and return a reservation ID. |
| R3 — No clash | Reject overlapping confirmed stays and invalid date ranges. |
| R4 — Cancel | Mark the reservation cancelled so it no longer blocks dates. |
| R5 — View | Find reservation details by ID; unknown ID returns null. |

A stay is half-open: check-in is included and check-out is excluded. Thus 12–14 Nov and 14–16 Nov do not overlap.

## Run on Windows

From this folder, run:

```powershell
java HotelBooking.java
java HotelBooking.java --race
```

The normal demo prints the nine expected lines from the supplied P03 starter ZIP. The race demo intentionally shows two accepted bookings for the same room and dates. This is not a missing P03 fix: P03 demonstrates the check-then-act race; the database-level fix belongs to P09.

## Verify on Windows (JDK 17+)

Run the included regression checks:

```powershell
.\verify.ps1
```

The regression harness checks R1–R5, adjacent stays, overlapping stays, cancellation, lookup, confirmation count and the intentionally visible race.

## Limitations

Reservations disappear when the process stops because storage is in memory. The race is intentionally not fixed in P03. Persistence, API endpoints, distributed coordination and the database concurrency fix are later-practice work.
