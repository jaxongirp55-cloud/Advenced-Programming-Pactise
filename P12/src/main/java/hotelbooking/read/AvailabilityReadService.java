package hotelbooking.read;

import hotelbooking.cache.AvailabilityCache;
import hotelbooking.rooms.domain.Room;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.LongAdder;

@Service
public class AvailabilityReadService {
    private final JdbcTemplate primary;
    private final JdbcTemplate replica;
    private final AvailabilityCache cache;
    private final LongAdder databaseReads = new LongAdder();
    private final LongAdder replicaFallbacks = new LongAdder();
    public AvailabilityReadService(@Qualifier("jdbcTemplate") JdbcTemplate primary,
                                   @Qualifier("replicaJdbcTemplate") JdbcTemplate replica,
                                   AvailabilityCache cache) {
        this.primary = primary; this.replica = replica; this.cache = cache;
    }
    public List<String> freeRooms(LocalDate from, LocalDate to, boolean readPrimary) {
        if (to == null || from == null || !to.isAfter(from)) throw new IllegalArgumentException("checkOut must be after checkIn");
        var cached = cache.get(from, to);
        if (cached.isPresent()) return cached.get();
        JdbcTemplate selected = readPrimary ? primary : replica;
        try {
            List<String> result = query(selected, from, to);
            cache.put(from, to, result);
            return result;
        } catch (DataAccessException replicaFailure) {
            if (readPrimary) throw replicaFailure;
            replicaFallbacks.increment();
            List<String> result = query(primary, from, to);
            cache.put(from, to, result);
            return result;
        }
    }
    private List<String> query(JdbcTemplate jdbc, LocalDate from, LocalDate to) {
        databaseReads.increment();
        return jdbc.query("""
            SELECT r.room_number FROM rooms r
            WHERE r.active=TRUE AND NOT EXISTS (
              SELECT 1 FROM reservations b WHERE b.room_number=r.room_number
                AND b.status IN ('HELD','CONFIRMED') AND b.check_in < ? AND ? < b.check_out
            ) ORDER BY r.room_number
            """, (rs, n) -> rs.getString(1), to, from);
    }
    public ReadStats stats() { return new ReadStats(databaseReads.sum(), replicaFallbacks.sum()); }
    public record ReadStats(long databaseReads, long replicaFallbacks) { }
}
