# P01 Requirements

## Three customer actions
| ID | Action | Expected outcome |
|---|---|---|
| A1 — View availability | Customer opens a concert | App shows how many tickets remain, from 0 to 20 |
| A2 — Request a ticket | Customer selects Book | App saves one confirmed booking and shows a reference, or returns Sold out / already booked |
| A3 — Check booking | Customer opens My booking and supplies the agreed identity or reference | App reads and shows the actual saved status without creating another booking |

## Two booking rules

**BR1 — Capacity:** For every concert, confirmed saved bookings must never exceed 20. With 19 tickets already confirmed, if Alex and Emma submit overlapping requests, exactly one new booking is saved and the other customer receives Sold out. The final saved count is 20, never 21.

**BR2 — One per customer:** A customer can have at most one confirmed booking for the same concert. Repeating the same request must not create another booking; where the request can be identified safely, show the existing booking/reference.

## Three quality concerns
| Concern | Why it matters | Observable success condition |
|---|---|---|
| Correctness and data integrity | A good-looking screen must not overbook | Confirmed saved count stays between 0 and 20; Confirmed can later be found |
| Reliability and recoverability | A lost reply can leave the customer unsure | Customer can check the saved status; retry does not create a duplicate |
| Usability and clarity | Customers should not have to interpret technical errors | Each attempt ends with plain Confirmed + reference, Sold out, or already booked |

## Acceptance examples
1. 19 of 20 tickets are confirmed; Alex books; one record is saved and the remaining count becomes 0.
2. 20 of 20 are confirmed; Alex sees Sold out; no new booking is saved and count remains 20.
3. Alex and Emma overlap for the last ticket; one is Confirmed, one receives Sold out, saved count remains 20.
4. Alex clicks Book again for the same concert; no second booking is saved.
5. Alex loses the response; when he checks My booking, the app reports the actual saved status.

These are planning requirements, not claims that a working app has already been implemented or load-tested.
