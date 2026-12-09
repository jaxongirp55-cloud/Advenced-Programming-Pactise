CREATE TABLE IF NOT EXISTS guest_accounts (
  guest_id VARCHAR(120) PRIMARY KEY,
  balance_cents BIGINT NOT NULL CHECK (balance_cents >= 0)
);
CREATE TABLE IF NOT EXISTS payments (
  payment_id UUID PRIMARY KEY,
  reservation_id VARCHAR(40) NOT NULL,
  guest_id VARCHAR(120) NOT NULL REFERENCES guest_accounts(guest_id),
  amount_cents BIGINT NOT NULL CHECK (amount_cents > 0),
  status VARCHAR(20) NOT NULL CHECK (status IN ('CAPTURED','REFUNDED','DECLINED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_payment_per_reservation UNIQUE (reservation_id)
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_payments_reservation_id ON payments(reservation_id);

INSERT INTO guest_accounts(guest_id,balance_cents) VALUES
 ('maya@example.com',500000),('omar@example.com',500000),('nora@example.com',500000)
ON CONFLICT (guest_id) DO NOTHING;
