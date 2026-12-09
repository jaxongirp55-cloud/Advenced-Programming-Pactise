package hotelbooking.api;

import hotelbooking.cache.AvailabilityCache;
import hotelbooking.read.AvailabilityReadService;
import hotelbooking.read.ReadYourWrites;
import hotelbooking.reservations.domain.*;
import hotelbooking.reservations.internal.BookingService;
import hotelbooking.reliability.IdempotentBookingService;
import hotelbooking.stats.Stats;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class ReservationController {
    private final AvailabilityReadService availability;
    private final BookingService bookings;
    private final IdempotentBookingService idempotent;
    private final ReadYourWrites readYourWrites;
    private final AvailabilityCache cache;
    private final Stats stats;
    public ReservationController(AvailabilityReadService availability, BookingService bookings,
            IdempotentBookingService idempotent, ReadYourWrites readYourWrites, AvailabilityCache cache, Stats stats) {
        this.availability = availability; this.bookings = bookings; this.idempotent = idempotent;
        this.readYourWrites = readYourWrites; this.cache = cache; this.stats = stats;
    }
    @GetMapping("/rooms/availability")
    public Map<String,Object> available(@RequestParam LocalDate checkIn, @RequestParam LocalDate checkOut,
            @CookieValue(name=ReadYourWrites.COOKIE_NAME, required=false) String lastWrite) {
        List<String> rooms = availability.freeRooms(checkIn, checkOut, readYourWrites.mustReadPrimary(lastWrite));
        return Map.of("checkIn", checkIn, "checkOut", checkOut, "rooms", rooms);
    }
    @PostMapping("/reservations")
    public ResponseEntity<?> reserve(@Valid @RequestBody ReserveRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey, HttpServletResponse response) {
        if (idempotencyKey.length() > 128 || idempotencyKey.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid Idempotency-Key required");
        BookingResult result = idempotent.reserve(idempotencyKey, request);
        if (result.outcome() == BookingResult.Outcome.ACCEPTED) {
            cache.invalidateAll();
            response.addHeader("Set-Cookie", ReadYourWrites.COOKIE_NAME + "=" + readYourWrites.newCookieValue() + "; Max-Age=30; Path=/; SameSite=Lax; HttpOnly");
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        }
        HttpStatus status = switch (result.outcome()) {
            case INVALID_DATES -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case UNAVAILABLE, CONFLICT -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(result);
    }
    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<?> cancel(@PathVariable String id, HttpServletResponse response) {
        boolean cancelled = bookings.cancel(id);
        if (!cancelled) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("cancelled", false));
        cache.invalidateAll();
        response.addHeader("Set-Cookie", ReadYourWrites.COOKIE_NAME + "=" + readYourWrites.newCookieValue() + "; Max-Age=30; Path=/; SameSite=Lax; HttpOnly");
        return ResponseEntity.ok(Map.of("cancelled", true));
    }
    @GetMapping("/reservations/{id}")
    public Reservation view(@PathVariable String id) {
        return bookings.view(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }
    @GetMapping("/stats") public Stats.Snapshot stats() { return stats.snapshot(); }

    public record ReserveRequest(@NotBlank String guestName, @Email @NotBlank String guestEmail,
                                 @NotBlank String roomNumber, @jakarta.validation.constraints.NotNull LocalDate checkIn,
                                 @jakarta.validation.constraints.NotNull LocalDate checkOut) {
        public Guest guest() { return new Guest(guestName, guestEmail); }
        public DateRange stay() { return new DateRange(checkIn, checkOut); }
    }
}
