package hotelbooking.reservations.domain;

import java.time.Instant;

public record Reservation(
        String id, Guest guest, String roomNumber, DateRange stay,
        ReservationStatus status, long version, Instant createdAt) {
    public Reservation withStatus(ReservationStatus next) {
        return new Reservation(id, guest, roomNumber, stay, next, version + 1, createdAt);
    }
    public boolean blocks(String room, DateRange requested) {
        return roomNumber.equals(room) && status != ReservationStatus.CANCELLED && stay.overlaps(requested);
    }
}
