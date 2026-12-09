package hotelbooking.reliability;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** P12b: durable decision is recorded before phase-two messages are sent. */
@Component
public class TwoPhaseCommitCoordinator {
    private final JdbcTemplate decisionLog;
    public TwoPhaseCommitCoordinator(JdbcTemplate decisionLog) { this.decisionLog = decisionLog; }
    public Outcome execute(String transactionId, List<Participant> participants) {
        if (transactionId == null || !transactionId.matches("[A-Za-z0-9_-]{1,100}")) throw new IllegalArgumentException("Invalid transaction id");
        List<Participant> prepared = new ArrayList<>();
        for (Participant participant : participants) {
            if (!participant.prepare(gid(participant, transactionId))) {
                writeDecision(transactionId, "ABORT");
                for (Participant ready : prepared) ready.rollbackPrepared(gid(ready, transactionId));
                return Outcome.ABORTED;
            }
            prepared.add(participant);
        }
        writeDecision(transactionId, "COMMIT"); // durable before any participant commits
        if (Boolean.parseBoolean(System.getenv().getOrDefault("HOTEL_CRASH_BETWEEN_PHASES", "false"))) {
            throw new SimulatedCoordinatorCrash("Crash after durable COMMIT decision and before phase two");
        }
        for (Participant participant : prepared) participant.commitPrepared(gid(participant, transactionId));
        return Outcome.COMMITTED;
    }
    public void recoverCommit(String transactionId, List<Participant> participants) {
        String decision = decisionLog.queryForObject("SELECT decision FROM distributed_decisions WHERE transaction_id=?", String.class, transactionId);
        if (!"COMMIT".equals(decision)) throw new IllegalStateException("Only a durable COMMIT decision can be completed automatically");
        for (Participant participant : participants) participant.commitPrepared(gid(participant, transactionId));
    }
    private void writeDecision(String id, String decision) {
        decisionLog.update("INSERT INTO distributed_decisions(transaction_id,decision) VALUES (?,?) ON CONFLICT (transaction_id) DO UPDATE SET decision=EXCLUDED.decision", id, decision);
    }
    private static String gid(Participant participant, String id) { return participant.name() + "_" + id.replace("-", ""); }
    public enum Outcome { COMMITTED, ABORTED }
    public static class SimulatedCoordinatorCrash extends RuntimeException {
        public SimulatedCoordinatorCrash(String message) { super(message); }
    }
}
