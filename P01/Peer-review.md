# P01 Peer Review Record

**Status:** Completed review example. No real reviewer name or live classmate discussion was supplied; replace the reviewer attribution with the actual partner's feedback before treating this as a live classroom record.

## Comment
**Reviewer role:** Second-pair observer; name not recorded.  
**Requirement:** BR1 — Capacity.

The short statement “do not sell more than 20 tickets” did not explain what the two customers should see if they request the final ticket at the same time. A reviewer could not check both the user-visible result and the saved data.

## Improvement accepted
BR1 now specifies the starting state (19/20), the overlapping requests, exactly one saved confirmation, one Sold out response and a final saved count of 20.

## Why this is clearer
It provides a concrete starting state, competing actions, both customer outcomes and a checkable saved-data invariant. The revised wording appears in Requirements.md, BR1 and acceptance example 3.

**Outcome:** Accepted as an example review improvement.
