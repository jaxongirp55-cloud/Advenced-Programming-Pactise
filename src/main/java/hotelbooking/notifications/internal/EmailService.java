package hotelbooking.notifications.internal;

import hotelbooking.notifications.api.Note;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Notifications-owned email delivery adapter.
 * The lab records a simulated send in notifications.emails; an SMTP provider can
 * replace the log action without changing the public Note contract.
 */
@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JdbcTemplate jdbc;

    public EmailService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void send(String eventId, Note note) {
        jdbc.update("""
            INSERT INTO notifications.emails(
                event_id, reservation_id, recipient, guest_name, room_number,
                check_in, check_out, subject, status, sent_at
            )
            VALUES (?::uuid, ?, ?, ?, ?, ?, ?, ?, 'SENT', now())
            ON CONFLICT (event_id) DO NOTHING
            """,
            eventId,
            note.reservationId(),
            note.email(),
            note.guestName(),
            note.roomNumber(),
            note.checkIn(),
            note.checkOut(),
            "Booking confirmation " + note.reservationId());

        log.info("Simulated confirmation email for event {} to {} (reservation {})",
                eventId, note.email(), note.reservationId());
    }
}
