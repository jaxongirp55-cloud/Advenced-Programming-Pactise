package hotelbooking.reservations.internal;

import hotelbooking.broker.RedisStreamBroker;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Reservations-owned relay: it reads and marks the reservation outbox, and
 * delegates only transport operations to the shared broker adapter.
 */
@Component
public class OutboxRelay {
    private final JdbcTemplate jdbc;
    private final RedisStreamBroker broker;

    public OutboxRelay(JdbcTemplate jdbc, RedisStreamBroker broker) {
        this.jdbc = jdbc;
        this.broker = broker;
    }

    @Scheduled(fixedDelayString = "${hotel.outbox.relay-delay-ms:1000}")
    public void publishPending() {
        List<OutboxEvent> pending = jdbc.query(
                "SELECT id,event_id,event_type,payload::text FROM notification_outbox WHERE published_at IS NULL ORDER BY id LIMIT 25",
                (rs, n) -> new OutboxEvent(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)));

        for (OutboxEvent event : pending) {
            try {
                broker.publish("hotel:notifications", Map.of(
                        "eventId", event.eventId(),
                        "eventType", event.eventType(),
                        "payload", event.payload()));
                jdbc.update(
                        "UPDATE notification_outbox SET published_at=now(),attempts=attempts+1,last_error=NULL WHERE id=? AND published_at IS NULL",
                        event.id());
            } catch (RuntimeException brokerUnavailable) {
                jdbc.update(
                        "UPDATE notification_outbox SET attempts=attempts+1,last_error=? WHERE id=?",
                        brokerUnavailable.getMessage(), event.id());
            }
        }
    }

    private record OutboxEvent(long id, String eventId, String eventType, String payload) {
    }
}
