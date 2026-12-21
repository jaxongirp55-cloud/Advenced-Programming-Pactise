package hotelbooking.reservations.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import hotelbooking.notifications.api.NotificationMessage;
import hotelbooking.notifications.api.NotificationSender;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Reservations-owned outbox writer. The INSERT participates in the same
 * transaction as the reservation write.
 */
@Primary
@Component("outboxNotificationSender")
public class OutboxNotificationSender implements NotificationSender {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public OutboxNotificationSender(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public void sendConfirmation(NotificationMessage message) {
        try {
            String payload = json.writeValueAsString(Map.of(
                    "reservationId", message.reservationId(),
                    "guest", message.guestName(),
                    "email", message.email(),
                    "roomNumber", message.roomNumber(),
                    "checkIn", message.checkIn().toString(),
                    "checkOut", message.checkOut().toString()));
            jdbc.update(
                    "INSERT INTO notification_outbox(event_id,event_type,payload) VALUES (?, 'ReservationConfirmed', ?::jsonb)",
                    UUID.randomUUID(), payload);
        } catch (JsonProcessingException failure) {
            throw new IllegalArgumentException("Could not encode notification outbox payload", failure);
        }
    }
}
