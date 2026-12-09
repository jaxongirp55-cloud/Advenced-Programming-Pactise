package hotelbooking.rooms.internal;

import hotelbooking.rooms.api.RoomCatalog;
import hotelbooking.rooms.domain.Room;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcRoomCatalog implements RoomCatalog {
    private final JdbcTemplate jdbc;
    public JdbcRoomCatalog(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public List<Room> findAllActive() {
        return jdbc.query("SELECT room_number, room_type FROM rooms WHERE active=TRUE ORDER BY room_number",
                (rs, n) -> new Room(rs.getString(1), rs.getString(2)));
    }
    @Override public Optional<Room> findByNumber(String number) {
        return jdbc.query("SELECT room_number, room_type FROM rooms WHERE room_number=? AND active=TRUE",
                (rs, n) -> new Room(rs.getString(1), rs.getString(2)), number).stream().findFirst();
    }
}
