# P08 — Redis Availability Cache

This folder contains the P08 cache-aside implementation and experiment evidence.

## Included
- `src/main/java/hotelbooking/cache/AvailabilityCache.java`: Redis cache-aside implementation.
- `src/main/java/hotelbooking/stats/Stats.java`: cache/database counters used for observation.
- `docs/cache-experiment.md`: cold-cache, warm-cache and invalidation experiment procedure.
- `docs/adr-002-cache-availability.md`: cache decision and trade-offs.

## Main outcome
Repeated availability reads can be served from Redis; booking/cancellation invalidates the cache. PostgreSQL remains the source of truth and the TTL bounds stale entries.
