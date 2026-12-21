CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE SCHEMA IF NOT EXISTS notifications;

DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'replicator') THEN
    CREATE ROLE replicator WITH REPLICATION LOGIN PASSWORD 'hotel_replication_password';
  END IF;
END $$;

CREATE TABLE IF NOT EXISTS rooms (
  room_number VARCHAR(16) PRIMARY KEY,
  room_type VARCHAR(40) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS reservations (
  id VARCHAR(40) PRIMARY KEY,
  guest_name VARCHAR(120) NOT NULL,
  guest_email VARCHAR(180) NOT NULL,
  room_number VARCHAR(16) NOT NULL REFERENCES rooms(room_number),
  check_in DATE NOT NULL,
  check_out DATE NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('HELD','CONFIRMED','CANCELLED')),
  version BIGINT NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (check_out > check_in)
);
CREATE INDEX IF NOT EXISTS idx_reservations_room_dates ON reservations(room_number, check_in, check_out);
CREATE INDEX IF NOT EXISTS idx_reservations_status ON reservations(status);

-- P09 database-enforced invariant: confirmed stays are half-open [check_in, check_out).
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS reservations_no_confirmed_overlap;
ALTER TABLE reservations ADD CONSTRAINT reservations_no_confirmed_overlap
  EXCLUDE USING gist (
    room_number WITH =,
    daterange(check_in, check_out, '[)') WITH &&
  ) WHERE (status IN ('HELD','CONFIRMED'));

CREATE TABLE IF NOT EXISTS idempotency_keys (
  idempotency_key VARCHAR(128) PRIMARY KEY,
  request_hash CHAR(64) NOT NULL,
  reservation_id VARCHAR(40),
  response_status INTEGER,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  completed_at TIMESTAMPTZ
);

-- Reservations owns the outbox because event intent is committed with the booking.
CREATE TABLE IF NOT EXISTS notification_outbox (
  id BIGSERIAL PRIMARY KEY,
  event_id UUID NOT NULL UNIQUE,
  event_type VARCHAR(80) NOT NULL,
  payload JSONB NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  published_at TIMESTAMPTZ,
  attempts INTEGER NOT NULL DEFAULT 0,
  last_error TEXT
);
CREATE INDEX IF NOT EXISTS idx_outbox_pending ON notification_outbox(created_at) WHERE published_at IS NULL;

CREATE TABLE IF NOT EXISTS saga_log (
  saga_id UUID PRIMARY KEY,
  reservation_id VARCHAR(40) NOT NULL,
  state VARCHAR(40) NOT NULL,
  payment_reference VARCHAR(80),
  version BIGINT NOT NULL DEFAULT 0,
  details JSONB NOT NULL DEFAULT '{}'::jsonb,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS distributed_decisions (
  transaction_id VARCHAR(128) PRIMARY KEY,
  decision VARCHAR(12) NOT NULL CHECK (decision IN ('COMMIT','ABORT')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Seed 40 rooms for the P07 capacity exercise (R7 through R46).
INSERT INTO rooms(room_number, room_type)
SELECT 'R' || n, CASE WHEN n >= 39 THEN 'DELUXE' ELSE 'STANDARD' END
FROM generate_series(7, 46) AS n
ON CONFLICT (room_number) DO NOTHING;

-- Create the physical replication slot after the database is initialized.
DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_replication_slots WHERE slot_name = 'hotel_replica_slot') THEN
    PERFORM pg_create_physical_replication_slot('hotel_replica_slot');
  END IF;
END $$;

CREATE TABLE IF NOT EXISTS front_desk_edits (
  entity_id VARCHAR(120) PRIMARY KEY,
  version_vector JSONB NOT NULL,
  payload JSONB NOT NULL,
  edit_status VARCHAR(20) NOT NULL CHECK (edit_status IN ('CURRENT','CONFLICTED')),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Notifications owns only objects in its own schema.
CREATE TABLE IF NOT EXISTS notifications.notification_deliveries (
  event_id UUID PRIMARY KEY,
  status VARCHAR(20) NOT NULL CHECK (status IN ('PROCESSING','DELIVERED','FAILED')),
  attempts INTEGER NOT NULL DEFAULT 1,
  delivered_at TIMESTAMPTZ,
  last_error TEXT
);

CREATE TABLE IF NOT EXISTS notifications.emails (
  event_id UUID PRIMARY KEY,
  reservation_id VARCHAR(40) NOT NULL,
  recipient VARCHAR(180) NOT NULL,
  guest_name VARCHAR(120) NOT NULL,
  room_number VARCHAR(16) NOT NULL,
  check_in DATE NOT NULL,
  check_out DATE NOT NULL,
  subject VARCHAR(200) NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('SENT','FAILED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  sent_at TIMESTAMPTZ
);
