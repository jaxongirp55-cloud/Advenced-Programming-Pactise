package hotelbooking.reliability;

import hotelbooking.api.ReservationController.ReserveRequest;
import hotelbooking.reservations.domain.BookingResult;
import hotelbooking.reservations.internal.BookingService;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** P11: claim the idempotency key and create the reservation in the same primary-DB transaction. */
@Service
public class IdempotentBookingService {
    private final JdbcTemplate jdbc;
    private final BookingService bookings;
    private final TransactionTemplate transaction;
    public IdempotentBookingService(JdbcTemplate jdbc, BookingService bookings, PlatformTransactionManager tx) {
        this.jdbc = jdbc; this.bookings = bookings; this.transaction = new TransactionTemplate(tx);
    }
    public BookingResult reserve(String key, ReserveRequest request) {
        String hash = IdempotencyRequestFingerprint.sha256(request.guestName() + "|" + request.guestEmail() + "|" + request.roomNumber() + "|" + request.checkIn() + "|" + request.checkOut());
        return transaction.execute(status -> {
            int claimed = jdbc.update("INSERT INTO idempotency_keys(idempotency_key,request_hash) VALUES (?,?) ON CONFLICT DO NOTHING", key, hash);
            if (claimed == 0) {
                Existing existing = jdbc.queryForObject("SELECT request_hash,reservation_id,response_status FROM idempotency_keys WHERE idempotency_key=? FOR UPDATE",
                        (rs, n) -> new Existing(rs.getString(1), rs.getString(2), (Integer) rs.getObject(3)), key);
                if (!hash.equals(existing.requestHash())) throw new IdempotencyConflictException("The same idempotency key was used with a different request body");
                if (existing.reservationId() == null) throw new IdempotencyConflictException("The original request has no completed result; retry after checking its state");
                return BookingResult.accepted(existing.reservationId());
            }
            BookingResult result = bookings.reserve(request.guest(), request.roomNumber(), request.stay());
            if (result.outcome() == BookingResult.Outcome.ACCEPTED) {
                jdbc.update("UPDATE idempotency_keys SET reservation_id=?,response_status=201,completed_at=now() WHERE idempotency_key=?",
                        result.reservationId(), key);
            } else {
                jdbc.update("DELETE FROM idempotency_keys WHERE idempotency_key=?", key);
            }
            return result;
        });
    }
    private record Existing(String requestHash, String reservationId, Integer status) { }
    public static class IdempotencyConflictException extends RuntimeException {
        public IdempotencyConflictException(String message) { super(message); }
    }
}
