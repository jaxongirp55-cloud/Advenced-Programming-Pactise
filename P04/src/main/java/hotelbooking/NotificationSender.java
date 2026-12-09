package hotelbooking;

// What BookingService needs: "tell the guest". How the message travels is not its business.
public interface NotificationSender {
    void sendConfirmation(Reservation reservation);
}
