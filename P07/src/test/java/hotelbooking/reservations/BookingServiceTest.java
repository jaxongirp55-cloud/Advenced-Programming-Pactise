package hotelbooking.reservations;

import hotelbooking.notifications.api.NotificationSender;
import hotelbooking.reservations.domain.*;
import hotelbooking.reservations.internal.BookingService;
import hotelbooking.reservations.api.ReservationStore;
import hotelbooking.rooms.api.RoomCatalog;
import hotelbooking.rooms.domain.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    RoomCatalog rooms; ReservationStore store; NotificationSender notifications; BookingService service;
    Guest guest = new Guest("Maya", "maya@example.com");
    DateRange stay = new DateRange(LocalDate.of(2026,11,12), LocalDate.of(2026,11,14));
    @BeforeEach void setUp() {
        rooms=mock(RoomCatalog.class); store=mock(ReservationStore.class); notifications=mock(NotificationSender.class);
        when(rooms.findByNumber("R7")).thenReturn(Optional.of(new Room("R7","STANDARD")));
        when(store.hasOverlap(eq("R7"),any())).thenReturn(false);
        when(store.save(any())).thenAnswer(inv -> inv.getArgument(0));
        service=new BookingService(rooms,store,notifications);
    }
    @Test void savesAReservationAndReturnsItsIdentifier() {
        var result=service.reserve(guest,"R7",stay);
        assertEquals(BookingResult.Outcome.ACCEPTED,result.outcome()); assertNotNull(result.reservationId()); verify(store).save(any());
    }
    @Test void locksRoomBeforeCheckingOverlap() {
        service.reserve(guest,"R7",stay); var order=inOrder(store); order.verify(store).lockRoom("R7"); order.verify(store).hasOverlap("R7",stay);
    }
    @Test void overlappingStayIsRejected() {
        when(store.hasOverlap("R7",stay)).thenReturn(true);
        assertEquals(BookingResult.Outcome.UNAVAILABLE,service.reserve(guest,"R7",stay).outcome()); verify(store,never()).save(any());
    }
    @Test void invalidDatesAreRejectedBeforeStorage() {
        assertEquals(BookingResult.Outcome.INVALID_DATES,service.reserve(guest,"R7",new DateRange(stay.checkIn(),stay.checkIn())).outcome()); verifyNoInteractions(store);
    }
    @Test void missingRoomIsRejected() {
        when(rooms.findByNumber("R99")).thenReturn(Optional.empty());
        assertEquals(BookingResult.Outcome.NOT_FOUND,service.reserve(guest,"R99",stay).outcome()); verifyNoInteractions(store);
    }
    @Test void acceptedBookingEmitsNotificationContract() {
        service.reserve(guest,"R7",stay); verify(notifications).sendConfirmation(argThat(message -> message.email().equals(guest.email()) && message.roomNumber().equals("R7")));
    }
}
