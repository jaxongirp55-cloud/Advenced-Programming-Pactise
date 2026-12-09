package hotelbooking.read;

import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.Instant;

@Component
public class ReadYourWrites {
    public static final String COOKIE_NAME = "hotel_last_write";
    private final Duration stickyWindow = Duration.ofSeconds(30);
    public boolean mustReadPrimary(String cookieValue) {
        if (cookieValue == null || cookieValue.isBlank()) return false;
        try {
            Instant writtenAt = Instant.ofEpochMilli(Long.parseLong(cookieValue));
            Duration age = Duration.between(writtenAt, Instant.now());
            // Invalid/future timestamps are treated conservatively as primary reads.
            return age.isNegative() || age.compareTo(stickyWindow) <= 0;
        } catch (RuntimeException invalidCookie) { return true; }
    }
    public String newCookieValue() { return Long.toString(Instant.now().toEpochMilli()); }
}
