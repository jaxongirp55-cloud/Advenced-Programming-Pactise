package hotelbooking.notifications.internal;

import hotelbooking.notifications.api.NotificationSender;
import hotelbooking.notifications.api.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("emailNotificationSender")
public class EmailNotificationSender implements NotificationSender {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationSender.class);
    @Override public void sendConfirmation(NotificationMessage r) {
        // Replace this adapter with an SMTP provider in a deployment. It is intentionally side-effect safe for the lab.
        log.info("Confirmation queued for {} ({})", r.email(), r.reservationId());
    }
}
