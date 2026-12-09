package hotelbooking.payments.api;
public interface PaymentService {
    PaymentStatus takeDeposit(String reservationId, String guestId, long amountCents);
    PaymentStatus refund(String reservationId);
}
