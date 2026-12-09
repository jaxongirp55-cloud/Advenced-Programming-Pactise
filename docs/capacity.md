# P07 — Capacity estimate

This is a transparent teaching estimate, not observed production traffic.

| Input | Baseline | Meaning |
|---|---:|---|
| Visitors per day | 1,440 | Expected distinct daily visitors |
| Availability searches per visitor | 20 | Read requests generated per visitor |
| Bookings per day | 20 | Successful reservation writes |
| Peak factor | 10 | Peak-to-average multiplier for rough sizing |
| Rooms | 40 | Initial catalogue size |

## Derived workload

- Searches/day = `1,440 × 20 = 28,800`.
- Average search rate = `28,800 ÷ 86,400 ≈ 0.333 requests/second`.
- Peak search rate = `0.333 × 10 ≈ 3.33 requests/second`.
- Average booking rate = `20 ÷ 86,400 ≈ 0.00023 bookings/second`.
- Peak booking rate = `0.00023 × 10 ≈ 0.0023 bookings/second`.

These assumptions imply a read-heavy workload. P08 therefore measures availability caching; P12 introduces a read replica. Neither is a substitute for measuring real traffic, query latency, cache hit rate, replication lag and connection-pool saturation.

## Measurement record

Record the date, machine, Docker/PostgreSQL version, request count, median/p95 latency, database reads and cache hit rate when running the lab. Do not insert guessed measurements here.
