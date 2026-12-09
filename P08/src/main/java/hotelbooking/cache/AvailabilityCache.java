package hotelbooking.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.LongAdder;

@Component
public class AvailabilityCache {
    private final StringRedisTemplate redis;
    private final LongAdder hits = new LongAdder();
    private final LongAdder misses = new LongAdder();
    public AvailabilityCache(StringRedisTemplate redis) { this.redis = redis; }
    private String key(LocalDate from, LocalDate to) { return "hotel:availability:" + from + ":" + to; }
    public Optional<List<String>> get(LocalDate from, LocalDate to) {
        try {
            String v = redis.opsForValue().get(key(from, to));
            if (v == null) { misses.increment(); return Optional.empty(); }
            hits.increment();
            return Optional.of(v.isBlank() ? List.of() : Arrays.asList(v.split(",", -1)));
        } catch (RuntimeException unavailable) { misses.increment(); return Optional.empty(); }
    }
    public void put(LocalDate from, LocalDate to, List<String> rooms) {
        try { redis.opsForValue().set(key(from, to), String.join(",", rooms), Duration.ofSeconds(20)); }
        catch (RuntimeException ignored) { /* Cache outage must not take down the booking flow. */ }
    }
    public void invalidateAll() {
        try {
            var keys = redis.keys("hotel:availability:*");
            if (keys != null && !keys.isEmpty()) redis.delete(keys);
        } catch (RuntimeException ignored) { /* TTL is the fallback when Redis is unavailable. */ }
    }
    public CacheStats stats() { return new CacheStats(hits.sum(), misses.sum()); }
    public record CacheStats(long hits, long misses) { }
}
