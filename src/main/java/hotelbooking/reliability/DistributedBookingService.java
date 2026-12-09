package hotelbooking.reliability;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** P12b executable 2PC sample coordinating the hotel and payments databases. */
@Service
public class DistributedBookingService {
    private final DataSource hotel;
    private final DataSource payments;
    private final TwoPhaseCommitCoordinator coordinator;
    public DistributedBookingService(@Qualifier("primaryDataSource") DataSource hotel,
            @Qualifier("paymentsDataSource") DataSource payments, TwoPhaseCommitCoordinator coordinator) {
        this.hotel = hotel; this.payments = payments; this.coordinator = coordinator;
    }
    public DistributedResult book(String reservationId, String guestName, String guestEmail, String room,
            LocalDate checkIn, LocalDate checkOut, long depositCents) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) throw new IllegalArgumentException("Invalid date range");
        if (depositCents <= 0) throw new IllegalArgumentException("Deposit must be positive");
        if (guestName == null || guestName.isBlank() || guestEmail == null || guestEmail.isBlank() || room == null || room.isBlank())
            throw new IllegalArgumentException("Guest and room details are required");
        String transactionId = UUID.randomUUID().toString();
        Participant hotelParticipant = new PostgresParticipant("hotel", hotel, connection -> {
            try (PreparedStatement ps = connection.prepareStatement("""
                INSERT INTO reservations(id,guest_name,guest_email,room_number,check_in,check_out,status,version,created_at,updated_at)
                VALUES (?,?,?,?,?,?,'CONFIRMED',0,now(),now())
                """)) {
                ps.setString(1, reservationId); ps.setString(2, guestName); ps.setString(3, guestEmail);
                ps.setString(4, room); ps.setObject(5, checkIn); ps.setObject(6, checkOut); ps.executeUpdate();
            } catch (SQLException e) { throw new IllegalStateException(e); }
        });
        Participant paymentParticipant = new PostgresParticipant("payments", payments, connection -> {
            try (PreparedStatement debit = connection.prepareStatement("UPDATE guest_accounts SET balance_cents=balance_cents-? WHERE guest_id=? AND balance_cents>=?")) {
                debit.setLong(1, depositCents); debit.setString(2, guestEmail); debit.setLong(3, depositCents);
                if (debit.executeUpdate() != 1) throw new IllegalStateException("Insufficient payment balance");
            } catch (SQLException e) { throw new IllegalStateException(e); }
            try (PreparedStatement insert = connection.prepareStatement("INSERT INTO payments(payment_id,reservation_id,guest_id,amount_cents,status) VALUES (?,?,?,?, 'CAPTURED')")) {
                insert.setObject(1, UUID.randomUUID()); insert.setString(2, reservationId); insert.setString(3, guestEmail);
                insert.setLong(4, depositCents); insert.executeUpdate();
            } catch (SQLException e) { throw new IllegalStateException(e); }
        });
        TwoPhaseCommitCoordinator.Outcome outcome = coordinator.execute(transactionId, List.of(hotelParticipant, paymentParticipant));
        return new DistributedResult(transactionId, reservationId, outcome);
    }
    public void recover(String transactionId) {
        coordinator.recoverCommit(transactionId, List.of(
                new PostgresParticipant("hotel", hotel, c -> { }),
                new PostgresParticipant("payments", payments, c -> { })));
    }
    public record DistributedResult(String transactionId, String reservationId, TwoPhaseCommitCoordinator.Outcome outcome) { }
}
