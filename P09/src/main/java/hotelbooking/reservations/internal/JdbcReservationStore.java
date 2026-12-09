package hotelbooking.reservations.internal;

import hotelbooking.reservations.api.ReservationStore;
import hotelbooking.reservations.domain.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcReservationStore implements ReservationStore {
    private final JdbcTemplate jdbc;
    public JdbcReservationStore(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override public void lockRoom(String roomNumber) {
        jdbc.query("SELECT room_number FROM rooms WHERE room_number=? FOR UPDATE", rs -> { }, roomNumber);
    }
    @Override public boolean hasOverlap(String roomNumber, DateRange stay) {
        Integer count = jdbc.queryForObject("""
            SELECT count(*) FROM reservations
            WHERE room_number=? AND status IN ('HELD','CONFIRMED')
              AND check_in < ? AND ? < check_out
            """, Integer.class, roomNumber, stay.checkOut(), stay.checkIn());
        return count != null && count > 0;
    }
    @Override public Reservation save(Reservation r) {
        try {
            jdbc.update("""
                INSERT INTO reservations(id,guest_name,guest_email,room_number,check_in,check_out,status,version,created_at,updated_at)
                VALUES (?,?,?,?,?,?,?,0,?,?)
                """, r.id(), r.guest().name(), r.guest().email(), r.roomNumber(), r.stay().checkIn(), r.stay().checkOut(),
                    r.status().name(), Timestamp.from(r.createdAt()), Timestamp.from(r.createdAt()));
            return r;
        } catch (DuplicateKeyException ex) { throw ex; }
    }
    @Override public Optional<Reservation> find(String id) {
        return jdbc.query("SELECT * FROM reservations WHERE id=?", (rs, n) -> map(rs), id).stream().findFirst();
    }
    @Override public boolean cancel(String id) {
        return jdbc.update("UPDATE reservations SET status='CANCELLED', version=version+1, updated_at=now() WHERE id=? AND status IN ('HELD','CONFIRMED')", id) == 1;
    }
    @Override public List<Reservation> findAll() {
        return jdbc.query("SELECT * FROM reservations ORDER BY created_at", (rs, n) -> map(rs));
    }
    @Override public long countConfirmed(String roomNumber, DateRange stay) {
        Long n = jdbc.queryForObject("SELECT count(*) FROM reservations WHERE room_number=? AND status='CONFIRMED' AND check_in < ? AND ? < check_out",
                Long.class, roomNumber, stay.checkOut(), stay.checkIn());
        return n == null ? 0 : n;
    }
    private Reservation map(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new Reservation(rs.getString("id"), new Guest(rs.getString("guest_name"), rs.getString("guest_email")),
                rs.getString("room_number"), new DateRange(rs.getDate("check_in").toLocalDate(), rs.getDate("check_out").toLocalDate()),
                ReservationStatus.valueOf(rs.getString("status")), rs.getLong("version"), rs.getTimestamp("created_at").toInstant());
    }
}
