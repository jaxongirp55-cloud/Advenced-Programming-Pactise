package hotelbooking.reliability;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** P12c vector clock: detects causality and concurrent edits without pretending wall clocks are ordered. */
public record VersionVector(Map<String, Long> counters) {
    public VersionVector {
        Map<String,Long> copy = new HashMap<>();
        if (counters != null) counters.forEach((k,v) -> { if (k == null || k.isBlank() || v == null || v < 0) throw new IllegalArgumentException("Invalid vector entry"); copy.put(k,v); });
        counters = Collections.unmodifiableMap(copy);
    }
    public VersionVector increment(String node) {
        Map<String,Long> next = new HashMap<>(counters); next.merge(node, 1L, Long::sum); return new VersionVector(next);
    }
    public VersionVector merge(VersionVector other) {
        Map<String,Long> merged = new HashMap<>(counters);
        other.counters.forEach((node, count) -> merged.merge(node, count, Math::max));
        return new VersionVector(merged);
    }
    public Relation compare(VersionVector other) {
        boolean less = false, greater = false;
        var nodes = new java.util.HashSet<String>(counters.keySet()); nodes.addAll(other.counters.keySet());
        for (String node : nodes) {
            long a = counters.getOrDefault(node, 0L), b = other.counters.getOrDefault(node, 0L);
            if (a < b) less = true; if (a > b) greater = true;
        }
        if (less && greater) return Relation.CONCURRENT;
        if (less) return Relation.BEFORE;
        if (greater) return Relation.AFTER;
        return Relation.EQUAL;
    }
    public enum Relation { BEFORE, AFTER, EQUAL, CONCURRENT }
}
