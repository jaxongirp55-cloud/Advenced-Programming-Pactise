package hotelbooking.broker;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.domain.Range;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Shared transport adapter for Redis Streams.
 * Business modules depend on this small API rather than RedisTemplate directly.
 */
@Component
public class RedisStreamBroker {
    private final StringRedisTemplate redis;

    public RedisStreamBroker(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public RecordId publish(String stream, Map<String, String> values) {
        return redis.opsForStream().add(stream, values);
    }

    public List<MapRecord<String, Object, Object>> readAll(String stream) {
        return redis.opsForStream().range(stream, Range.unbounded());
    }
}
