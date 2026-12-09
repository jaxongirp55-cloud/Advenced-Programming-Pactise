package hotelbooking;

import java.time.LocalDate;

// The stay: check-in day included, check-out day excluded (half-open).
public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public boolean isValid() {
        return checkOut.isAfter(checkIn);
    }

    // Two stays overlap when they share at least one night.
    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }
}
