package hotelbooking.reservations.internal;

import hotelbooking.notifications.api.NotificationSender;
import hotelbooking.notifications.api.NotificationMessage;
import hotelbooking.reservations.api.ReservationStore;
import hotelbooking.reservations.domain.*;
import hotelbooking.rooms.api.RoomCatalog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
public class BookingService {
    private final RoomCatalog rooms;
    private final ReservationStore store;
    private final NotificationSender notifications;

    public BookingService(RoomCatalog rooms, ReservationStore store, NotificationSender notifications) {
        this.rooms = rooms; this.store = store; this.notifications = notifications;
    }

    @Transactional
    public BookingResult reserve(Guest guest, String roomNumber, DateRange stay) {
        if (stay == null || !stay.isValid()) return BookingResult.of(BookingResult.Outcome.INVALID_DATES, "Check-out must be after check-in");
        if (rooms.findByNumber(roomNumber).isEmpty()) return BookingResult.of(BookingResult.Outcome.NOT_FOUND, "Room not found");
        // P09: database row lock serializes competing requests across app instances.
        store.lockRoom(roomNumber);
        if (store.hasOverlap(roomNumber, stay)) return BookingResult.of(BookingResult.Outcome.UNAVAILABLE, "Room is unavailable for those dates");
        Reservation reservation = new Reservation(UUID.randomUUID().toString(), guest, roomNumber, stay,
                ReservationStatus.CONFIRMED, 0, Instant.now());
        Reservation saved = store.save(reservation);
        // P04/P10: a bounded-queue rejection does not undo a booking. P12c's outbox write
        // is part of the same transaction, so a database failure must roll the transaction back.
        try { notifications.sendConfirmation(new NotificationMessage(saved.id(), saved.guest().name(), saved.guest().email(),
                saved.roomNumber(), saved.stay().checkIn(), saved.stay().checkOut())); }
        catch (hotelbooking.notifications.api.NotificationBackpressureException rejected) {
            // Exposed through /stats; use the durable outbox in the final P12c composition.
        }
        return BookingResult.accepted(saved.id());
    }

    @Transactional
    public boolean cancel(String id) { return store.cancel(id); }

    @Transactional(readOnly = true)
    public java.util.Optional<Reservation> view(String id) { return store.find(id); }
}
