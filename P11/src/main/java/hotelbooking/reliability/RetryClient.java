package hotelbooking.reliability;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/** Bounded retry helper; callers must reuse the same idempotency key for every attempt. */
public final class RetryClient {
    private RetryClient() { }
    public static <T> T execute(Supplier<T> request, int maxAttempts, Duration baseDelay) {
        Objects.requireNonNull(request); Objects.requireNonNull(baseDelay);
        if (maxAttempts < 1 || maxAttempts > 8) throw new IllegalArgumentException("maxAttempts must be between 1 and 8");
        RuntimeException last = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try { return request.get(); }
            catch (RetryableRequestException ex) {
                last = ex;
                if (attempt == maxAttempts) break;
                long ceiling = Math.min(5_000L, baseDelay.toMillis() * (1L << (attempt - 1)));
                long sleep = ceiling <= 0 ? 0 : ThreadLocalRandom.current().nextLong(ceiling + 1);
                try { Thread.sleep(sleep); }
                catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); throw new IllegalStateException("Retry interrupted", interrupted); }
            }
        }
        throw last == null ? new IllegalStateException("Request failed without an exception") : last;
    }
    public static class RetryableRequestException extends RuntimeException {
        public RetryableRequestException(String message, Throwable cause) { super(message, cause); }
    }
}
