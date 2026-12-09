package hotelbooking.read;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
class ReadYourWritesTest {
    private final ReadYourWrites policy=new ReadYourWrites();
    @Test void noCookieUsesReplica() { assertFalse(policy.mustReadPrimary(null)); }
    @Test void recentWriteCookieUsesPrimary() { assertTrue(policy.mustReadPrimary(Long.toString(Instant.now().toEpochMilli()))); }
    @Test void oldWriteCookieCanUseReplica() { assertFalse(policy.mustReadPrimary(Long.toString(Instant.now().minusSeconds(60).toEpochMilli()))); }
    @Test void malformedCookieFallsBackToPrimary() { assertTrue(policy.mustReadPrimary("not-a-timestamp")); }
    @Test void futureCookieFallsBackToPrimary() { assertTrue(policy.mustReadPrimary(Long.toString(Instant.now().plusSeconds(30).toEpochMilli()))); }
}
