package hotelbooking.notifications.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import hotelbooking.broker.RedisStreamBroker;
import hotelbooking.notifications.api.Note;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Notifications-owned consumer. It touches only the Notifications schema. */
@Component
public class OutboxStreamConsumer {
    private final RedisStreamBroker broker;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final EmailService emails;

    public OutboxStreamConsumer(RedisStreamBroker broker, JdbcTemplate jdbc,
                                ObjectMapper json, EmailService emails) {
        this.broker = broker;
        this.jdbc = jdbc;
        this.json = json;
        this.emails = emails;
    }

    @Scheduled(fixedDelayString = "${hotel.outbox.consumer-delay-ms:1500}")
    public void consume() {
        List<MapRecord<String, Object, Object>> records;
        try {
            records = broker.readAll("hotel:notifications");
        } catch (RuntimeException unavailable) {
            return;
        }
        if (records == null) return;

        for (MapRecord<String, Object, Object> record : records) {
            Map<Object, Object> values = record.getValue();
            Object eventIdValue = values.get("eventId");
            if (eventIdValue == null) continue;
            String eventId = eventIdValue.toString();

            int claimed = jdbc.update(
                    "INSERT INTO notifications.notification_deliveries(event_id,status) VALUES (?,'PROCESSING') ON CONFLICT DO NOTHING",
                    eventId);
            if (claimed == 0) {
                String current = jdbc.queryForObject(
                        "SELECT status FROM notifications.notification_deliveries WHERE event_id=?",
                        String.class, eventId);
                if ("DELIVERED".equals(current)) continue;
                // A previous process may have died after claiming the event. Reclaim non-delivered rows.
                jdbc.update(
                        "UPDATE notifications.notification_deliveries SET status='PROCESSING',attempts=attempts+1 WHERE event_id=? AND status<>'DELIVERED'",
                        eventId);
            }

            try {
                Object payloadValue = values.get("payload");
                String payloadJson = payloadValue == null ? "{}" : payloadValue.toString();
                Map<String, Object> payload = json.readValue(payloadJson, new TypeReference<>() { });
                Note note = new Note(
                        required(payload, "reservationId"),
                        required(payload, "guest"),
                        required(payload, "email"),
                        required(payload, "roomNumber"),
                        LocalDate.parse(required(payload, "checkIn")),
                        LocalDate.parse(required(payload, "checkOut")));

                emails.send(eventId, note);
                jdbc.update(
                        "UPDATE notifications.notification_deliveries SET status='DELIVERED',delivered_at=now(),last_error=NULL WHERE event_id=?",
                        eventId);
            } catch (Exception failure) {
                jdbc.update(
                        "UPDATE notifications.notification_deliveries SET status='FAILED',attempts=attempts+1,last_error=? WHERE event_id=?",
                        failure.getMessage(), eventId);
            }
        }
    }

    private static String required(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("Missing notification field: " + key);
        }
        return value.toString();
    }
}
