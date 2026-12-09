package hotelbooking;

// Added in Step 7 without changing BookingService. Simulated, like the email sender.
public class SmsNotificationSender implements NotificationSender {
    private int sent;

    public int sent() {
        return sent;
    }

    @Override
    public void sendConfirmation(Reservation reservation) {
        sent++;
    }
}
