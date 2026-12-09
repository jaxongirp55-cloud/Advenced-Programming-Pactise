# P09 — Four concurrency strategies

The final application uses the database strategies; the first two are teaching comparisons.

## 1. In-process lock (single JVM only)

```java
private final ConcurrentMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();
public <T> T withRoomLock(String room, Supplier<T> work) {
    ReentrantLock lock = locks.computeIfAbsent(room, ignored -> new ReentrantLock());
    lock.lock();
    try { return work.get(); }
    finally { lock.unlock(); }
}
```

Limitation: a second application process has a different lock map and can still race.

## 2. Database row lock

```sql
BEGIN;
SELECT room_number FROM rooms WHERE room_number = 'R7' FOR UPDATE;
-- Check overlap, then insert the reservation.
COMMIT;
```

`JdbcReservationStore.lockRoom` implements this path. Every competing request must lock the same room row in the same primary database.

## 3. Optimistic version check

```sql
UPDATE reservations
SET status = 'CANCELLED', version = version + 1, updated_at = now()
WHERE id = :id AND version = :expected_version;
```

Exactly one affected row means the caller won; zero means the caller used a stale version and must reload/resolve. This pattern is appropriate for updating an existing record; it does not replace the room-overlap exclusion invariant.

## 4. Database exclusion constraint

`db/init.sql` creates `reservations_no_confirmed_overlap` using GiST over `(room_number, daterange(check_in, check_out, '[)'))` for HELD/CONFIRMED stays. This prevents overlapping active stays even if application code has a bug or multiple app instances race.
