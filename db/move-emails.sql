-- P14 migration: move legacy email/delivery tables into the Notifications-owned schema.
-- Safe for both a database with legacy public tables and a fresh DB initialized by db/init.sql.
BEGIN;

CREATE SCHEMA IF NOT EXISTS notifications;

DO $$
BEGIN
  IF to_regclass('public.emails') IS NOT NULL
     AND to_regclass('notifications.emails') IS NULL THEN
    ALTER TABLE public.emails SET SCHEMA notifications;
  ELSIF to_regclass('notifications.emails') IS NULL THEN
    CREATE TABLE notifications.emails (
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
  END IF;

  IF to_regclass('public.notification_deliveries') IS NOT NULL
     AND to_regclass('notifications.notification_deliveries') IS NULL THEN
    ALTER TABLE public.notification_deliveries SET SCHEMA notifications;
  ELSIF to_regclass('notifications.notification_deliveries') IS NULL THEN
    CREATE TABLE notifications.notification_deliveries (
      event_id UUID PRIMARY KEY,
      status VARCHAR(20) NOT NULL CHECK (status IN ('PROCESSING','DELIVERED','FAILED')),
      attempts INTEGER NOT NULL DEFAULT 1,
      delivered_at TIMESTAMPTZ,
      last_error TEXT
    );
  END IF;
END $$;

COMMIT;
