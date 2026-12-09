package hotelbooking.reliability;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TwoPhaseCommitCoordinatorTest {
    @Test void commitsOnlyAfterAllParticipantsPrepare() {
        JdbcTemplate log=mock(JdbcTemplate.class); TwoPhaseCommitCoordinator c=new TwoPhaseCommitCoordinator(log);
        AtomicBoolean committed=new AtomicBoolean(); Participant a=participant("hotel",true,committed), b=participant("payments",true,committed);
        assertEquals(TwoPhaseCommitCoordinator.Outcome.COMMITTED,c.execute("tx_1",List.of(a,b)));
        verify(log).update(contains("distributed_decisions"),eq("tx_1"),eq("COMMIT")); assertTrue(committed.get());
    }
    @Test void onePrepareFailureAbortsAlreadyPreparedParticipants() {
        JdbcTemplate log=mock(JdbcTemplate.class); TwoPhaseCommitCoordinator c=new TwoPhaseCommitCoordinator(log);
        AtomicBoolean rolled=new AtomicBoolean(); Participant a=new Participant(){public String name(){return "hotel";}public boolean prepare(String id){return true;}public void commitPrepared(String id){fail("must not commit");}public void rollbackPrepared(String id){rolled.set(true);}};
        Participant b=new Participant(){public String name(){return "payments";}public boolean prepare(String id){return false;}public void commitPrepared(String id){fail("must not commit");}public void rollbackPrepared(String id){}};
        assertEquals(TwoPhaseCommitCoordinator.Outcome.ABORTED,c.execute("tx_2",List.of(a,b))); assertTrue(rolled.get());
        verify(log).update(contains("distributed_decisions"),eq("tx_2"),eq("ABORT"));
    }
    @Test void validatesTransactionIdBeforeTouchingParticipants() {
        var c=new TwoPhaseCommitCoordinator(mock(JdbcTemplate.class)); assertThrows(IllegalArgumentException.class,()->c.execute("bad;drop",List.of()));
    }
    @Test void recoverRequiresDurableCommitDecision() {
        JdbcTemplate log=mock(JdbcTemplate.class); when(log.queryForObject(anyString(),eq(String.class),eq("tx_3"))).thenReturn("ABORT");
        var c=new TwoPhaseCommitCoordinator(log); assertThrows(IllegalStateException.class,()->c.recoverCommit("tx_3",List.of()));
    }
    private Participant participant(String name,boolean ready,AtomicBoolean committed){ return new Participant(){public String name(){return name;}public boolean prepare(String id){return ready;}public void commitPrepared(String id){committed.set(true);}public void rollbackPrepared(String id){}}; }
}
