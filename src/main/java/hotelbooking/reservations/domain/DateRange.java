package hotelbooking.reservations.domain;

import java.time.LocalDate;
import java.util.Objects;

/** A hotel stay is half-open: check-in is included and check-out is excluded. */
public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public DateRange {
        Objects.requireNonNull(checkIn, "checkIn");
        Objects.requireNonNull(checkOut, "checkOut");
    }
    public boolean isValid() { return checkOut.isAfter(checkIn); }
    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }
}
