package hotelbooking.api;

import hotelbooking.notifications.internal.QueuedNotificationSender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationStatsController {
    private final QueuedNotificationSender queue;
    public NotificationStatsController(QueuedNotificationSender queue) { this.queue = queue; }
    @GetMapping("/stats") public QueuedNotificationSender.NotificationCounts stats() { return queue.counts(); }
}
