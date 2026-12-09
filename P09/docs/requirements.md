# Requirements and invariants

## P03 baseline R1–R5

- R1 Search: list rooms available for the half-open stay `[checkIn, checkOut)`.
- R2 Book: reserve an available room and return a reservation identifier.
- R3 No clash: no two active reservations can overlap for the same room; `checkOut` must be after `checkIn`.
- R4 Cancel: cancellation changes status and releases the room for later dates.
- R5 View: a reservation can be retrieved by identifier.

## P04 R6

Save a booking before attempting a confirmation notification. A notification failure must not remove or undo a booking. The P04 snapshot tests this with a fake sender.

## Later practice invariants

- P05: every rule has exactly one owning bounded context; messages crossing a boundary have explicit fields.
- P06: code dependencies follow public module contracts; Notifications has no compile-time dependency on the other business modules.
- P07: the REST API uses PostgreSQL-backed storage; booking rules remain independent of the concrete persistence adapter.
- P08: a cache hit may serve an unexpired availability read; successful booking/cancellation invalidates availability keys.
- P09: the database must reject overlapping active stays even when two application instances race.
- P10: notification work uses a bounded queue; overload is observable and does not grow memory without a limit.
- P11: one idempotency key and one request fingerprint produce at most one booking; a changed request body under the same key is rejected.
- P12: a recent writer must read from the primary; ordinary reads may use the replica; replica failure falls back to the primary.
- P12b: each participant prepares before the durable COMMIT decision; the decision is stored before phase two.
- P12c: booking and notification intent are committed in one database transaction; saga compensations are explicit; vector clocks reveal concurrent edits.
