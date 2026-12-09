# P01 Project Scope — Claire's Concert Ticket Booking

## Problem
Claire receives concert ticket requests through messages. It is difficult to maintain an accurate confirmed-booking list, especially when customers request the final ticket at the same time. Customers also need to know whether their booking was actually saved.

## People and needs
| Person | Need | Successful result |
|---|---|---|
| Claire, organiser | One accurate confirmed list per concert | Saved confirmed bookings never exceed capacity |
| Customer, e.g. Alex or Emma | View availability and request one ticket | Receives a truthful Confirmed or Sold out result |
| Returning customer | Check an earlier request | Finds the saved booking and its current status |

## Version-one scope
**In scope:** show availability; request one ticket; enforce one ticket per customer per concert; save confirmed bookings; allow a customer to check the saved result; keep no more than 20 confirmed bookings per concert.

**Out of scope:** numbered seats; multiple tickets per customer; payments or refunds; cancellation or waiting list; transfers/resale; real email or SMS delivery; marketing; admin analytics; real venue or customer data.

## Constraints and assumptions
1. Each concert has capacity 20.
2. Tickets are unnumbered.
3. A customer has at most one confirmed booking per concert.
4. A booking is successful only after its record is saved.
5. If two requests overlap for the last ticket, only one is confirmed.
6. No payment is collected.

## Open questions
- How will customer identity be verified for the one-ticket rule?
- What cancellation policy might a later version require?
- What should the customer see if the booking is saved but a notification fails?
- How long should booking history be retained, and who may read it?
- Who may create a concert and set its capacity?

These are deliberately unresolved. P01 does not silently add policies for features outside version one.
