package hotelbooking.api;

import hotelbooking.reliability.DistributedBookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/distributed")
public class DistributedBookingController {
    private final DistributedBookingService service;
    public DistributedBookingController(DistributedBookingService service) { this.service = service; }
    @PostMapping("/bookings")
    public ResponseEntity<?> book(@RequestBody DistributedRequest request) {
        var result = service.book(request.reservationId(), request.guestName(), request.guestEmail(), request.roomNumber(),
                request.checkIn(), request.checkOut(), request.depositCents());
        return result.outcome() == hotelbooking.reliability.TwoPhaseCommitCoordinator.Outcome.COMMITTED
                ? ResponseEntity.status(201).body(result) : ResponseEntity.status(409).body(result);
    }
    @PostMapping("/recover/{transactionId}")
    public ResponseEntity<?> recover(@PathVariable String transactionId) {
        service.recover(transactionId);
        return ResponseEntity.ok(Map.of("recovered", true, "transactionId", transactionId));
    }
    public record DistributedRequest(String reservationId, String guestName, String guestEmail, String roomNumber,
            LocalDate checkIn, LocalDate checkOut, long depositCents) { }
}
