package hotelbooking.reliability;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
class RetryClientTest {
    @Test void succeedsOnFirstAttempt() { assertEquals("ok", RetryClient.execute(() -> "ok", 3, Duration.ZERO)); }
    @Test void retriesTransientFailure() { AtomicInteger n=new AtomicInteger(); String value=RetryClient.execute(() -> { if(n.incrementAndGet()<3) throw new RetryClient.RetryableRequestException("temporary",null); return "ok"; }, 3, Duration.ZERO); assertEquals("ok",value); assertEquals(3,n.get()); }
    @Test void stopsAtConfiguredAttemptLimit() { AtomicInteger n=new AtomicInteger(); assertThrows(RetryClient.RetryableRequestException.class,()->RetryClient.execute(()->{n.incrementAndGet();throw new RetryClient.RetryableRequestException("down",null);},2,Duration.ZERO)); assertEquals(2,n.get()); }
    @Test void refusesUnboundedRetryCount() { assertThrows(IllegalArgumentException.class,()->RetryClient.execute(()->"ok",50,Duration.ZERO)); }
}
