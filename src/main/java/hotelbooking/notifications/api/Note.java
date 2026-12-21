package hotelbooking.notifications.api;

import java.time.LocalDate;

/**
 * Public notification value passed from the event consumer to delivery adapters.
 * It deliberately contains no reservation-domain or persistence implementation types.
 */
public record Note(
        String reservationId,
        String guestName,
        String email,
        String roomNumber,
        LocalDate checkIn,
        LocalDate checkOut) {
}
