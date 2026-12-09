#!/bin/sh
set -eu
# Permit the dedicated replication account to take a physical base backup.
echo "host replication replicator 0.0.0.0/0 scram-sha-256" >> "$PGDATA/pg_hba.conf"
