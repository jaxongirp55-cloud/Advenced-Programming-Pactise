package hotelbooking;

// What BookingService needs from storage. Today a list in memory; from P07 a database.
public interface ReservationStore {
    int count();

    boolean hasOverlap(Room room, DateRange stay);

    void save(Reservation reservation);

    // Returns null when no reservation has that id.
    Reservation find(String id);

    int countConfirmed(Room room, DateRange stay);
}
