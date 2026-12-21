# Notifications as a clean module (P14)

## Reaches into Notifications

The pre-P14 repository had one important ownership leak: `OutboxNotificationSender` and `OutboxRelay` were stored under `hotelbooking.notifications.internal`, although they write the `notification_outbox` table in the hotel database as part of the Reservations transaction. The notification delivery consumer also accessed its delivery table without a schema qualifier. This made ownership implicit and placed booking-side infrastructure inside Notifications.

| Reach / dependency | Before P14 | P14 ownership |
|---|---|---|
| Reservation confirmation intent | Notifications package wrote `notification_outbox` | Reservations internal package writes it in the booking transaction |
| Outbox polling and publishing | Notifications package | Reservations internal package |
| Redis Stream client | Relay and consumer directly depended on Redis client | Shared `hotelbooking.broker.RedisStreamBroker` adapter |
| Email and delivery records | Default/public schema or simulated log | Notifications owns `notifications.emails` and `notifications.notification_deliveries` |
| Email content contract | Message DTO lived in notifications API | Public `Note` record under Notifications API |

## What moved

| Component | Change | Reason |
|---|---|---|
| `OutboxNotificationSender` | Moved to `hotelbooking.reservations.internal` | The writer participates in the Reservations transaction and writes its outbox |
| `OutboxRelay` | Moved to `hotelbooking.reservations.internal` | Reservations owns the durable outbox lifecycle |
| Redis Stream access | Extracted to `hotelbooking.broker.RedisStreamBroker` | Shared transport adapter, not a business module |
| `Note` | Public contract at `hotelbooking.notifications.api.Note` | Consumers and adapters exchange a stable notification value |
| `EmailService` | Notifications internal component; SQL uses `notifications.emails` | Notifications alone owns email persistence |
| `OutboxStreamConsumer` | Remains in Notifications; uses shared broker and qualified schema tables | Delivery is Notifications behaviour |

## Give emails its own schema

The canonical schema is `notifications.emails`. It stores one row per event ID, with a unique primary key for idempotent delivery recording. `notifications.notification_deliveries` stores processing/deduplication status. The reservation outbox stays in the hotel/public schema and is owned by Reservations.

Run `psql -U hotel -d hotel -f db/move-emails.sql` against an existing local database. On a fresh database, `db/init.sql` creates the target schema and tables directly; the migration is safe to re-run. Do not run `docker compose down -v` against data you need to keep: `-v` deletes the Compose volumes.

## The rules the build checks

1. Only source files in the Notifications module may access `notifications.emails` or other `notifications.*` tables.
2. Any SQL table reference in Notifications code must be schema-qualified and must use only the `notifications` schema.
3. The Notifications module must not depend on Reservations, Rooms or Payments implementation packages; its public contract is the allowed crossing.

`TableOwnershipTest` scans production Java source and checks the two schema-ownership rules. The existing ArchUnit `ArchitectureBoundariesTest` continues to protect module dependency direction. To validate the negative case manually, temporarily add a query of `notifications.emails` to a class outside Notifications and run `mvn test`; the architecture test should fail with the offending file path. Remove the deliberately forbidden line and rerun.

## What P17 can now do

P17 can replace the shared-process event consumer with a separately deployed Notifications service. The service can own the same public `Note` event contract and the `notifications` schema, while Reservations continues to own and publish the outbox. Before extraction, add an event version, consumer-group/offset policy, service identity, deployment health checks and an operational retry/dead-letter policy. The P14 boundary makes that later change possible without moving reservation persistence into Notifications.

## Verification record

Source-level structure and ownership rules are implemented here. The repository environment used for this edit does not provide a local Maven/Docker execution context, so the target of 50 passing checks and the live database/email flow must be verified by running the commands above on the project machine. Do not treat source creation as proof that 50 checks have passed.
