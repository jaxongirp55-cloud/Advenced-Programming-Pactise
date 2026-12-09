package hotelbooking.notifications.internal;

import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/** P12c outbox relay. Consumers must deduplicate by eventId because publish/mark is at-least-once. */
@Component
public class OutboxRelay {
    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;
    public OutboxRelay(JdbcTemplate jdbc, StringRedisTemplate redis) { this.jdbc = jdbc; this.redis = redis; }
    @Scheduled(fixedDelayString="${hotel.outbox.relay-delay-ms:1000}")
    public void publishPending() {
        List<OutboxEvent> pending = jdbc.query("SELECT id,event_id,event_type,payload::text FROM notification_outbox WHERE published_at IS NULL ORDER BY id LIMIT 25",
                (rs,n) -> new OutboxEvent(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)));
        for (OutboxEvent event : pending) {
            try {
                RecordId ignored = redis.opsForStream().add("hotel:notifications", Map.of(
                        "eventId", event.eventId(), "eventType", event.eventType(), "payload", event.payload()));
                jdbc.update("UPDATE notification_outbox SET published_at=now(),attempts=attempts+1,last_error=NULL WHERE id=? AND published_at IS NULL", event.id());
            } catch (RuntimeException brokerUnavailable) {
                jdbc.update("UPDATE notification_outbox SET attempts=attempts+1,last_error=? WHERE id=?", brokerUnavailable.getMessage(), event.id());
            }
        }
    }
    private record OutboxEvent(long id, String eventId, String eventType, String payload) { }
}
