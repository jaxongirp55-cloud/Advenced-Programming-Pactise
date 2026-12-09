package hotelbooking.stats;

import hotelbooking.cache.AvailabilityCache;
import hotelbooking.notifications.internal.QueuedNotificationSender;
import hotelbooking.read.AvailabilityReadService;
import org.springframework.stereotype.Component;

@Component
public class Stats {
    private final AvailabilityCache cache;
    private final AvailabilityReadService reads;
    private final QueuedNotificationSender notifications;
    public Stats(AvailabilityCache cache, AvailabilityReadService reads, QueuedNotificationSender notifications) {
        this.cache = cache; this.reads = reads; this.notifications = notifications;
    }
    public Snapshot snapshot() { return new Snapshot(cache.stats(), reads.stats(), notifications.counts()); }
    public record Snapshot(AvailabilityCache.CacheStats cache, AvailabilityReadService.ReadStats reads,
                           QueuedNotificationSender.NotificationCounts notifications) { }
}
