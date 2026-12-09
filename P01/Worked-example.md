# P01 Worked Examples

## 1. Two customers request the last ticket
**Start:** Friday has 20 tickets; 19 are confirmed. Alex and Emma both want the final ticket.

**Action:** Both submit Book while their requests overlap.

**Result:** Exactly one is confirmed and receives a booking reference. The other receives Sold out. The saved count is 20, not 21.

## 2. Sold out
**Start:** Friday has 20 confirmed bookings for 20 tickets.

**Action:** Alex clicks Book.

**Result:** Alex sees Sold out. No new booking is saved and the count stays 20.

## 3. Repeated click
**Start:** Alex already has a confirmed ticket for Friday.

**Action:** Alex clicks Book again for that concert.

**Result:** The one-per-customer rule prevents a second booking. The app can show the existing booking/reference.

## 4. Lost reply
**Start:** Alex submits a request; the server may save it but the response is lost.

**Action:** Alex reopens the app and checks My booking instead of assuming the request failed.

**Result:** The app reads the saved record and reports its actual status. A retry does not create a duplicate.

## 5. Booking saved, notification unavailable
**Start:** Booking B42 is saved as Confirmed.

**Action:** The app attempts to send an email, but delivery is unavailable.

**Result:** B42 remains Confirmed and can be found later. Failed email must not be reported as a cancelled booking. Email is not part of P01 version one.
