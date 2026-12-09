package hotelbooking.reservations.domain;

public record BookingResult(Outcome outcome, String reservationId, String message) {
    public enum Outcome { ACCEPTED, UNAVAILABLE, INVALID_DATES, NOT_FOUND, CONFLICT }
    public static BookingResult accepted(String id) { return new BookingResult(Outcome.ACCEPTED, id, "Accepted"); }
    public static BookingResult of(Outcome outcome, String message) { return new BookingResult(outcome, null, message); }
}
