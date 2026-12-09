# P08 — Availability cache experiment

## Hypothesis

Repeated identical availability searches should reduce primary/replica database reads after the first miss. A booking or cancellation must invalidate the cached answer so stale availability is not served.

## Procedure

1. Start PostgreSQL and Redis: `docker compose up -d db replica redis`.
2. Start the app and clear Redis: `docker compose exec redis redis-cli FLUSHALL`.
3. Call the same `GET /rooms/availability` request repeatedly.
4. Record `/stats` database-read counters and response latency.
5. Book the target room using `POST /reservations`; call the same search again.
6. Confirm the room is no longer reported as available (cache invalidation).
7. Cancel the reservation and confirm the room appears again.
8. Repeat after `FLUSHALL` to compare cold-cache and warm-cache behaviour.

## Results — fill from an actual run

| Run | Requests | Median ms | p95 ms | DB reads | Cache hits | Notes |
|---|---:|---:|---:|---:|---:|---|
| Cold cache | — | — | — | — | — | Fill with measured values |
| Warm cache | — | — | — | — | — | Fill with measured values |
| After booking | — | — | — | — | — | Confirm invalidation |
| After cancellation | — | — | — | — | — | Confirm invalidation |

Do not report placeholder dashes as measured results. Record machine, date and Docker versions alongside the completed table.
