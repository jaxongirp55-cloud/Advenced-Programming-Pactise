# P12 — PostgreSQL Read Replica and Read-Your-Writes

This folder contains read routing and physical replica infrastructure.

## Included
- `src/main/java/hotelbooking/read/`: replica read service and read-your-writes policy.
- `src/main/java/hotelbooking/config/DataSourceConfig.java`: primary and replica datasource configuration.
- `src/test/java/hotelbooking/read/ReadYourWritesTest.java`: routing tests.
- `db/primary-init.sh`, `db/replica-entrypoint.sh`: primary/replica bootstrap.
- `docker-compose.yml`: local replica service setup.
- `docs/adr-006-read-replica.md`: design decision.

## Main outcome
Ordinary availability reads use the replica; a recent write routes immediate reads to the primary. Replica failure falls back to primary.
