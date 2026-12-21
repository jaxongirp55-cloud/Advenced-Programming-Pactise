# P14 — Make Notifications a clean module first

P14 continues from the P13 hotel-booking project. It enforces that Notifications owns its own schema and no other module reaches into it.

## Implemented changes

- Moved `OutboxNotificationSender` and `OutboxRelay` to `hotelbooking.reservations.internal`.
- Added shared `hotelbooking.broker.RedisStreamBroker`; publisher and consumer no longer depend directly on RedisTemplate.
- Added the public `hotelbooking.notifications.api.Note` record.
- Added Notifications-owned `EmailService`; it persists simulated sends to `notifications.emails`.
- Changed the stream consumer to use the shared broker and write only `notifications.*` tables.
- Added `db/move-emails.sql` and updated `db/init.sql`.
- Added `TableOwnershipTest`, alongside the existing ArchUnit module-boundary test.
- Updated the Modules draw.io page and added the Notifications schema ownership boundary.

## Run and verify

```bash
mvn clean test
docker compose up -d --wait
psql -U hotel -d hotel -f ../db/move-emails.sql
```

For a fresh Docker volume, `db/init.sql` creates the Notifications schema and tables automatically. The migration is idempotent. Do not use `docker compose down -v` when you need to retain local data.

The course checklist's final target is 50 green checks. This repository update has not been executed in a local Maven/Docker environment, so verify the count and the email/outbox flow on your machine before reporting it as passed.
