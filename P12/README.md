# P12 — PostgreSQL Read Replica and Read-Your-Writes

**Build:** run `mvn clean test` from this folder. The Maven entry point compiles the canonical integrated application and tests from `../src`; this folder contains the P12 replica routing and database bootstrap snapshot.

## Included
- `src/main/java/hotelbooking/read/`: replica read service and read-your-writes policy.
- `src/main/java/hotelbooking/config/DataSourceConfig.java`: primary/replica datasource configuration.
- `src/test/java/hotelbooking/read/ReadYourWritesTest.java`: routing tests.
- `db/primary-init.sh`, `db/replica-entrypoint.sh`: primary/replica bootstrap.
- `docker-compose.yml`: replica infrastructure.
- `docs/adr/adr-006-read-replica.md`: design decision.

Ordinary availability reads use the replica; reads immediately after a write use the primary. Replica failure falls back to primary.
