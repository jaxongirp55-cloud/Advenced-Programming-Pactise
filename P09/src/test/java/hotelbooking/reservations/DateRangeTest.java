package hotelbooking.reservations;

import hotelbooking.reservations.domain.DateRange;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class DateRangeTest {
    private final LocalDate d12 = LocalDate.of(2026, 11, 12);
    private final LocalDate d14 = LocalDate.of(2026, 11, 14);
    @Test void checkOutMustBeAfterCheckIn() { assertFalse(new DateRange(d12, d12).isValid()); }
    @Test void nextStayCanStartOnPreviousCheckOut() { assertFalse(new DateRange(d12,d14).overlaps(new DateRange(d14,d14.plusDays(2)))); }
    @Test void sharedNightOverlaps() { assertTrue(new DateRange(d12,d14).overlaps(new DateRange(d13(),d13().plusDays(2)))); }
    @Test void overlapIsSymmetric() { var a=new DateRange(d12,d14); var b=new DateRange(d13(),d13().plusDays(2)); assertEquals(a.overlaps(b),b.overlaps(a)); }
    @Test void disjointStayDoesNotOverlap() { assertFalse(new DateRange(d12,d14).overlaps(new DateRange(d14.plusDays(1),d14.plusDays(3)))); }
    private LocalDate d13() { return d12.plusDays(1); }
}
