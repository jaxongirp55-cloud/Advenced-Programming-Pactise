package hotelbooking.notifications.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import hotelbooking.notifications.api.NotificationSender;
import hotelbooking.notifications.api.NotificationMessage;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;

/** P12c: event intent is inserted in the same DB transaction as the booking. */
@Primary
@Component("outboxNotificationSender")
public class OutboxNotificationSender implements NotificationSender {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public OutboxNotificationSender(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }
    @Override public void sendConfirmation(NotificationMessage r) {
        try {
            String payload = json.writeValueAsString(Map.of(
                    "reservationId", r.reservationId(),
                    "guest", r.guestName(),
                    "email", r.email(),
                    "roomNumber", r.roomNumber(),
                    "checkIn", r.checkIn().toString(),
                    "checkOut", r.checkOut().toString()));
            jdbc.update("INSERT INTO notification_outbox(event_id,event_type,payload) VALUES (?, 'ReservationConfirmed', ?::jsonb)", UUID.randomUUID(), payload);
        } catch (JsonProcessingException failure) {
            throw new IllegalArgumentException("Could not encode notification outbox payload", failure);
        }
    }
}
