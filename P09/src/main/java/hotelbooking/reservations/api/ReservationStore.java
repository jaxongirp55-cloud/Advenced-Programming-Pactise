package hotelbooking.reservations.api;

import hotelbooking.reservations.domain.*;
import java.util.List;
import java.util.Optional;

public interface ReservationStore {
    default void lockRoom(String roomNumber) { /* in-memory implementation needs no cross-process lock */ }
    boolean hasOverlap(String roomNumber, DateRange stay);
    Reservation save(Reservation reservation);
    Optional<Reservation> find(String id);
    boolean cancel(String id);
    List<Reservation> findAll();
    long countConfirmed(String roomNumber, DateRange stay);
}
