package hotelbooking.api;

import hotelbooking.cache.AvailabilityCache;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/admin/cache")
public class AvailabilityController {
    private final AvailabilityCache cache;
    public AvailabilityController(AvailabilityCache cache) { this.cache = cache; }
    @PostMapping("/invalidate") public Map<String,Boolean> invalidate() { cache.invalidateAll(); return Map.of("invalidated", true); }
}
