package p03;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class P03VerificationTest {
    private DateRange stay(int checkIn, int checkOut) {
        return new DateRange(LocalDate.of(2026, 11, checkIn), LocalDate.of(2026, 11, checkOut));
    }

    @Test
    void searchAndBookingReturnReservationId() {
        ReservationStore store = new ReservationStore();
        EmailSender email = new EmailSender();
        BookingService service = new BookingService(List.of(HotelBooking.R7, HotelBooking.R8), store, email);

        assertEquals(List.of(HotelBooking.R7, HotelBooking.R8), service.findFreeRooms(stay(12, 14)));
        assertEquals("Accepted R101", service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(12, 14)).toString());
        assertEquals(1, email.sent());
    }

    @Test
    void overlappingStaysAreRejectedButAdjacentStaysAreAccepted() {
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(List.of(HotelBooking.R7), store, new EmailSender());

        assertEquals("Accepted R101", service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(12, 14)).toString());
        assertEquals("Unavailable", service.reserve(HotelBooking.OMAR, HotelBooking.R7, stay(13, 15)).toString());
        assertEquals("Accepted R102", service.reserve(HotelBooking.NORA, HotelBooking.R7, stay(14, 16)).toString());
        assertEquals(2, store.count());
    }

    @Test
    void invalidDatesAreRejected() {
        BookingService service = new BookingService(List.of(HotelBooking.R7), new ReservationStore(), new EmailSender());
        assertEquals("InvalidDates", service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(15, 15)).toString());
        assertEquals("InvalidDates", service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(16, 15)).toString());
    }

    @Test
    void cancellationAndViewWorkByReservationId() {
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(List.of(HotelBooking.R7), store, new EmailSender());
        BookingResult accepted = service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(12, 14));

        Reservation viewed = service.viewBooking(accepted.reservationId());
        assertNotNull(viewed);
        assertTrue(viewed.toString().contains("Maya"));
        assertTrue(viewed.toString().contains("R7"));
        assertNull(service.viewBooking("missing-id"));
        assertTrue(service.cancel(accepted.reservationId()));
        assertFalse(service.cancel(accepted.reservationId()));
        assertFalse(store.hasOverlap(HotelBooking.R7, stay(12, 14)));
    }

    @Test
    void p03DeliberatelyDemonstratesCheckThenActRace() throws Exception {
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(List.of(HotelBooking.R7), store, new EmailSender(), 300);
        DateRange sameStay = stay(12, 14);
        AtomicReference<BookingResult> maya = new AtomicReference<>();
        AtomicReference<BookingResult> omar = new AtomicReference<>();

        Thread first = new Thread(() -> maya.set(service.reserve(HotelBooking.MAYA, HotelBooking.R7, sameStay)));
        Thread second = new Thread(() -> omar.set(service.reserve(HotelBooking.OMAR, HotelBooking.R7, sameStay)));
        first.start();
        Thread.sleep(40);
        second.start();
        first.join();
        second.join();

        assertEquals("Accepted", maya.get().outcome());
        assertEquals("Accepted", omar.get().outcome());
        assertEquals(2, store.countConfirmed(HotelBooking.R7, sameStay));
    }
}
