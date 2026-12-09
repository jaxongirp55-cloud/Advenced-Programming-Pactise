package hotelbooking.payments.internal;

import hotelbooking.payments.api.PaymentService;
import hotelbooking.payments.api.PaymentStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class PostgresPaymentService implements PaymentService {
    private final JdbcTemplate payments;
    public PostgresPaymentService(@Qualifier("paymentsJdbcTemplate") JdbcTemplate payments) { this.payments = payments; }
    @Override @Transactional(transactionManager="paymentsTransactionManager")
    public PaymentStatus takeDeposit(String reservationId, String guestId, long amountCents) {
        if (amountCents <= 0) throw new IllegalArgumentException("Deposit must be positive");
        var existing = payments.query("SELECT status FROM payments WHERE reservation_id=? FOR UPDATE", (rs,n) -> rs.getString(1), reservationId);
        if (!existing.isEmpty()) return "CAPTURED".equals(existing.get(0)) ? PaymentStatus.PAID : PaymentStatus.UNAVAILABLE;
        int updated = payments.update("UPDATE guest_accounts SET balance_cents=balance_cents-? WHERE guest_id=? AND balance_cents>=?", amountCents, guestId, amountCents);
        if (updated == 0) return PaymentStatus.DECLINED;
        payments.update("INSERT INTO payments(payment_id,reservation_id,guest_id,amount_cents,status) VALUES (?,?,?,?, 'CAPTURED')",
                UUID.randomUUID(), reservationId, guestId, amountCents);
        return PaymentStatus.PAID;
    }
    @Override @Transactional(transactionManager="paymentsTransactionManager")
    public PaymentStatus refund(String reservationId) {
        var rows = payments.query("SELECT payment_id,guest_id,amount_cents FROM payments WHERE reservation_id=? AND status='CAPTURED' FOR UPDATE",
                (rs,n) -> new RefundRow(rs.getObject(1, UUID.class), rs.getString(2), rs.getLong(3)), reservationId);
        if (rows.isEmpty()) return PaymentStatus.UNAVAILABLE;
        RefundRow row = rows.get(0);
        payments.update("UPDATE guest_accounts SET balance_cents=balance_cents+? WHERE guest_id=?", row.amount(), row.guestId());
        payments.update("UPDATE payments SET status='REFUNDED' WHERE payment_id=?", row.paymentId());
        return PaymentStatus.REFUNDED;
    }
    private record RefundRow(UUID paymentId, String guestId, long amount) { }
}
