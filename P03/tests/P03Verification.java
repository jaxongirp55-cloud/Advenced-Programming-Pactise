import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Dependency-free regression checks for the P03 first-version requirements. */
public final class P03Verification {
    private static int checks;

    private P03Verification() { }

    public static void main(String[] args) throws Exception {
        verifySearchBookingClashAndAdjacentStay();
        verifyInvalidDatesCancellationAndView();
        verifyHalfOpenDateBoundary();
        verifyIntentionalRaceDemonstration();
        System.out.println("P03 verification passed: " + checks + " checks.");
    }

    private static void verifySearchBookingClashAndAdjacentStay() {
        ReservationStore store = new ReservationStore();
        EmailSender email = new EmailSender();
        BookingService service = new BookingService(List.of(HotelBooking.R7, HotelBooking.R8), store, email);

        check(service.findFreeRooms(stay(12, 14)).equals(List.of(HotelBooking.R7, HotelBooking.R8)),
                "R1: both rooms are initially available");
        check(service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(12, 14)).toString().equals("Accepted R101"),
                "R2: first booking receives R101");
        check(service.reserve(HotelBooking.OMAR, HotelBooking.R7, stay(13, 15)).toString().equals("Unavailable"),
                "R3: overlapping active booking is rejected");
        check(service.reserve(HotelBooking.NORA, HotelBooking.R7, stay(14, 16)).toString().equals("Accepted R102"),
                "R3: adjacent stay is accepted because checkout day is excluded");
    }

    private static void verifyInvalidDatesCancellationAndView() {
        ReservationStore store = new ReservationStore();
        EmailSender email = new EmailSender();
        BookingService service = new BookingService(List.of(HotelBooking.R7, HotelBooking.R8), store, email);

        BookingResult accepted = service.reserve(HotelBooking.MAYA, HotelBooking.R7, stay(12, 14));
        check(service.reserve(HotelBooking.OMAR, HotelBooking.R8, stay(15, 15)).toString().equals("InvalidDates"),
                "R3: check-out must be later than check-in");
        Reservation found = service.viewBooking("R101");
        check(found != null && found.toString().contains("Maya") && found.toString().contains("R7"),
                "R5: known reservation id returns reservation details");
        check(service.viewBooking("missing-id") == null, "R5: unknown reservation id returns null");
        check(service.cancel(accepted.reservationId()), "R4: existing reservation can be cancelled");
        check(!store.hasOverlap(HotelBooking.R7, stay(12, 14)), "R4: cancelled booking no longer blocks the room");
        check(email.sent() == 1, "one confirmation is sent for the one accepted booking");
    }

    private static void verifyHalfOpenDateBoundary() {
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(List.of(HotelBooking.R8), store, new EmailSender());
        check(service.reserve(HotelBooking.MAYA, HotelBooking.R8, stay(20, 22)).toString().equals("Accepted R101"),
                "R3: seed R8 booking is accepted");
        check(service.reserve(HotelBooking.NORA, HotelBooking.R8, stay(22, 24)).toString().equals("Accepted R102"),
                "R3: checkout and next check-in on same date do not overlap");
        check(service.reserve(HotelBooking.OMAR, HotelBooking.R8, stay(21, 23)).toString().equals("Unavailable"),
                "R3: sharing an actual night is rejected");
    }

    private static void verifyIntentionalRaceDemonstration() throws Exception {
        ReservationStore store = new ReservationStore();
        BookingService service = new BookingService(
                List.of(HotelBooking.R7, HotelBooking.R8), store, new EmailSender(), 300);
        DateRange dates = stay(12, 14);
        AtomicReference<BookingResult> maya = new AtomicReference<>();
        AtomicReference<BookingResult> omar = new AtomicReference<>();
        Thread first = new Thread(() -> maya.set(service.reserve(HotelBooking.MAYA, HotelBooking.R7, dates)));
        Thread second = new Thread(() -> omar.set(service.reserve(HotelBooking.OMAR, HotelBooking.R7, dates)));

        first.start();
        Thread.sleep(40);
        second.start();
        first.join();
        second.join();

        check(maya.get() != null && maya.get().outcome().equals("Accepted"),
                "race demo: first request is accepted");
        check(omar.get() != null && omar.get().outcome().equals("Accepted"),
                "race demo: second request is also accepted");
        check(store.countConfirmed(HotelBooking.R7, dates) == 2,
                "race demo: P03 intentionally demonstrates two confirmed overlapping bookings");
    }

    private static DateRange stay(int checkIn, int checkOut) {
        return new DateRange(LocalDate.of(2026, 11, checkIn), LocalDate.of(2026, 11, checkOut));
    }

    private static void check(boolean condition, String description) {
        checks++;
        if (!condition) throw new AssertionError("FAILED: " + description);
        System.out.println("PASS " + description);
    }
}
