# P07 — API verification checklist

Start dependencies with `docker compose up -d db replica payments redis`, wait for health checks, then run `mvn test` and `mvn spring-boot:run`.

## Endpoints

- `GET /rooms/availability?checkIn=YYYY-MM-DD&checkOut=YYYY-MM-DD`
- `POST /reservations` (JSON body and `Idempotency-Key` header)
- `GET /reservations/{id}`
- `DELETE /reservations/{id}`
- `GET /stats`
- `GET /notifications/stats`
- `POST /distributed/bookings` (P12b isolated lab)
- `POST /distributed/recover/{transactionId}` (P12b recovery)
- `PUT /front-desk/edits/{entityId}` with `X-Front-Desk-Node` (P12c version-vector lab)

## Manual checks

1. Search a valid date range; expect an array of available room numbers.
2. Book a free room with a new idempotency key; expect `201` and a reservation identifier.
3. Repeat the identical request with the same key; expect the same reservation identifier, not a second booking.
4. Reuse that key with a different body; expect `409 IDEMPOTENCY_CONFLICT`.
5. Request an overlapping stay; expect `409` and no second confirmed stay.
6. Cancel a reservation; expect `200`, then verify the room becomes available.
7. Search immediately after a write using the returned `hotel_last_write` cookie; the read is routed to the primary.
8. Inspect `/stats` and `/notifications/stats`; record the values and test queue saturation separately.
9. Stop the replica and repeat a normal availability search; the service should fall back to primary.

Save actual response bodies, timestamps and environment details in the evidence log. A successful `curl` command alone does not prove production readiness.
