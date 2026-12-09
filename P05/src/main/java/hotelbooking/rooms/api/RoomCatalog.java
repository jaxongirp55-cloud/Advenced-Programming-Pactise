package hotelbooking.rooms.api;

import hotelbooking.rooms.domain.Room;
import java.util.List;
import java.util.Optional;

public interface RoomCatalog {
    List<Room> findAllActive();
    Optional<Room> findByNumber(String number);
}
