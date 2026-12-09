package hotelbooking.saga;

import hotelbooking.payments.api.PaymentService;
import hotelbooking.payments.api.PaymentStatus;
import hotelbooking.reservations.domain.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Instant;
import java.util.UUID;

/** P12c: local transactions are coordinated as a saga with explicit compensations. */
@Service
public class BookingSagaService {
    private final JdbcTemplate hotel;
    private final PaymentService payments;
    private final TransactionTemplate hotelTransaction;
    public BookingSagaService(JdbcTemplate hotel, PaymentService payments, PlatformTransactionManager tx) {
        this.hotel = hotel;
        this.payments = payments;
        this.hotelTransaction = new TransactionTemplate(tx);
    }

    public SagaResult book(String reservationId, Guest guest, String room, DateRange stay, long depositCents) {
        UUID sagaId = UUID.randomUUID();
        if (stay == null || !stay.isValid()) return new SagaResult(sagaId, State.REJECTED, "Invalid stay");
        if (depositCents <= 0) return new SagaResult(sagaId, State.REJECTED, "Deposit must be positive");

        // Step 1 is one hotel-local transaction: persist both the hold and saga state.
        hotelTransaction.executeWithoutResult(status -> {
            hotel.update("INSERT INTO reservations(id,guest_name,guest_email,room_number,check_in,check_out,status,created_at,updated_at) VALUES (?,?,?,?,?,?,'HELD',?,?)",
                    reservationId, guest.name(), guest.email(), room, stay.checkIn(), stay.checkOut(), Instant.now(), Instant.now());
            saveState(sagaId, reservationId, State.ROOM_HELD, null);
        });

        // Step 2 is an independent payments-database transaction.
        PaymentStatus payment;
        try {
            payment = payments.takeDeposit(reservationId, guest.email(), depositCents);
        } catch (RuntimeException unavailable) {
            releaseHold(sagaId, reservationId, "Payment service unavailable; room hold released");
            return new SagaResult(sagaId, State.COMPENSATED, "Payment service unavailable; room hold released");
        }
        if (payment != PaymentStatus.PAID) {
            releaseHold(sagaId, reservationId, "Payment declined; room hold released");
            return new SagaResult(sagaId, State.COMPENSATED, "Payment declined; room hold released");
        }
        hotelTransaction.executeWithoutResult(status -> saveState(sagaId, reservationId, State.PAYMENT_CAPTURED, reservationId));

        // Step 3 is another hotel-local transaction. A failed confirmation triggers compensation.
        try {
            hotelTransaction.executeWithoutResult(status -> {
                int changed = hotel.update("UPDATE reservations SET status='CONFIRMED',version=version+1,updated_at=now() WHERE id=? AND status='HELD'", reservationId);
                if (changed != 1) throw new IllegalStateException("Room hold could not be confirmed");
                saveState(sagaId, reservationId, State.COMPLETED, reservationId);
            });
            return new SagaResult(sagaId, State.COMPLETED, "Booking confirmed and deposit captured");
        } catch (RuntimeException failure) {
            payments.refund(reservationId);
            releaseHold(sagaId, reservationId, "Confirmation failed; payment refunded and room hold released");
            return new SagaResult(sagaId, State.COMPENSATED, "Confirmation failed; payment refunded");
        }
    }

    private void releaseHold(UUID sagaId, String reservationId, String detail) {
        hotelTransaction.executeWithoutResult(status -> {
            hotel.update("UPDATE reservations SET status='CANCELLED',version=version+1,updated_at=now() WHERE id=? AND status='HELD'", reservationId);
            saveState(sagaId, reservationId, State.COMPENSATED, null);
        });
    }

    private void saveState(UUID sagaId, String reservationId, State state, String paymentReference) {
        hotel.update("""
            INSERT INTO saga_log(saga_id,reservation_id,state,payment_reference,version,details,updated_at)
            VALUES (?,?,?,?,0,'{}'::jsonb,now())
            ON CONFLICT (saga_id) DO UPDATE SET state=EXCLUDED.state,payment_reference=EXCLUDED.payment_reference,
              version=saga_log.version+1,updated_at=now()
            """, sagaId, reservationId, state.name(), paymentReference);
    }
    public enum State { ROOM_HELD, PAYMENT_CAPTURED, COMPLETED, COMPENSATED, REJECTED }
    public record SagaResult(UUID sagaId, State state, String message) { }
}
