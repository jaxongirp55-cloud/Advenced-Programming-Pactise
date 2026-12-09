#!/bin/sh
set -eu
: "${PGDATA:=/var/lib/postgresql/data/pgdata}"
mkdir -p "$PGDATA"
if [ ! -s "$PGDATA/PG_VERSION" ]; then
  until pg_isready -h db -p 5432 -U hotel -d hotel; do sleep 2; done
  rm -rf "$PGDATA"/*
  PGPASSWORD="$PGPASSWORD" pg_basebackup \
    -h db -p 5432 -U replicator -D "$PGDATA" \
    -X stream -S hotel_replica_slot -R -P
fi
exec postgres -D "$PGDATA" -c hot_standby=on -c max_prepared_transactions=10
