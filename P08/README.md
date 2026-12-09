# P08 — Redis Availability Cache

**Build:** run `mvn clean test` from this folder. Its Maven entry point compiles the canonical integrated source from `../src`, including the Redis cache and associated application tests. This folder contains the P08-specific implementation snapshot and experiment evidence.

## Included
- `src/main/java/hotelbooking/cache/AvailabilityCache.java`: Redis cache-aside implementation.
- `src/main/java/hotelbooking/stats/Stats.java`: cache/database counters.
- `docs/cache-experiment.md`: cold-cache, warm-cache and invalidation experiment.
- `docs/adr/adr-002-cache-availability.md`: design decision.

PostgreSQL remains the source of truth; Redis cache entries have a TTL and are invalidated after booking/cancellation.
