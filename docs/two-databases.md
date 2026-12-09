# P12b — Two-database transaction trace

The teaching transaction spans the hotel database and the payments database. It must either confirm both sides or be recovered according to the coordinator's durable decision.

## Expected successful trace

1. Hotel participant starts a local transaction and inserts the reservation.
2. Payments participant starts a local transaction, debits the guest account and inserts a payment.
3. Each participant executes `PREPARE TRANSACTION` with its stable global transaction ID.
4. Coordinator writes `COMMIT` to `distributed_decisions` in the hotel database.
5. Coordinator tells both participants to `COMMIT PREPARED`.
6. Verify the reservation and payment exist and that neither server has a leftover prepared transaction.

## Failure trace

Set `HOTEL_CRASH_BETWEEN_PHASES=true`. The coordinator throws after the durable COMMIT decision and before phase two. Restart without the crash flag and call `/distributed/recover/{transactionId}` with the recorded transaction ID. The recovery action must consult the durable decision; it must not guess based on which participant appears to have committed.

## Safety notes

Prepared transactions hold locks and can consume resources while the coordinator is unavailable. This is an isolated lab only. Do not enable prepared transactions casually on production databases; define monitoring, timeout, recovery ownership and an operator runbook first.
