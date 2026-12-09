package tools;

import hotelbooking.notifications.api.NotificationMessage;
import hotelbooking.notifications.internal.QueuedNotificationSender;
import java.time.LocalDate;

/** Local P10 queue saturation driver; run only in the teaching environment. */
public final class Burst {
    private Burst() { }
    public static void main(String[] args) {
        int capacity = args.length > 0 ? Integer.parseInt(args[0]) : 25;
        int messages = args.length > 1 ? Integer.parseInt(args[1]) : 100;
        QueuedNotificationSender sender = new QueuedNotificationSender(m -> {
            try { Thread.sleep(100); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, capacity);
        for (int i = 1; i <= messages; i++) {
            try {
                sender.sendConfirmation(new NotificationMessage("R" + i, "Guest", "guest@example.com",
                        "R7", LocalDate.now(), LocalDate.now().plusDays(1)));
            } catch (RuntimeException rejected) {
                System.out.println("Rejected message " + i + ": " + rejected.getMessage());
            }
        }
        sender.shutdown();
        System.out.println(sender.counts());
    }
}
