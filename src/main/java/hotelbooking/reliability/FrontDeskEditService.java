package hotelbooking.reliability;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

/** Stores concurrent front-desk edits with client-observed version vectors. */
@Service
public class FrontDeskEditService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public FrontDeskEditService(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    @Transactional
    public EditResult record(String entityId, String node, Map<String,Long> observedVector, Map<String,Object> payload) {
        if (entityId == null || entityId.isBlank() || node == null || !node.matches("[A-Za-z0-9_-]{1,80}"))
            throw new IllegalArgumentException("A valid entity id and front-desk node are required");
        VersionVector observed = new VersionVector(observedVector);
        VersionVector incoming = observed.increment(node);
        var rows = jdbc.query("SELECT version_vector::text FROM front_desk_edits WHERE entity_id=? FOR UPDATE",
                (rs,n) -> readVector(rs.getString(1)), entityId);
        if (rows.isEmpty()) {
            jdbc.update("INSERT INTO front_desk_edits(entity_id,version_vector,payload,edit_status) VALUES (?,?::jsonb,?::jsonb,'CURRENT')",
                    entityId, write(incoming.counters()), write(payload));
            return new EditResult(Status.CREATED, incoming, "First version stored");
        }
        VersionVector current = new VersionVector(rows.get(0));
        VersionVector.Relation relation = current.compare(incoming);
        if (relation == VersionVector.Relation.CONCURRENT) {
            VersionVector merged = current.merge(incoming);
            jdbc.update("UPDATE front_desk_edits SET version_vector=?::jsonb,edit_status='CONFLICTED',updated_at=now() WHERE entity_id=?",
                    write(merged.counters()), entityId);
            return new EditResult(Status.CONFLICTED, merged, "Concurrent edits detected; explicit field-level resolution is required");
        }
        if (relation == VersionVector.Relation.AFTER) {
            return new EditResult(Status.STALE, current, "Stored edit is newer; reload before editing");
        }
        if (relation == VersionVector.Relation.EQUAL) {
            return new EditResult(Status.DUPLICATE, current, "This version has already been stored");
        }
        jdbc.update("UPDATE front_desk_edits SET version_vector=?::jsonb,payload=?::jsonb,edit_status='CURRENT',updated_at=now() WHERE entity_id=?",
                write(incoming.counters()), write(payload), entityId);
        return new EditResult(Status.UPDATED, incoming, "Edit stored");
    }
    private Map<String,Long> readVector(String value) {
        try { return json.readValue(value, new TypeReference<Map<String,Long>>() { }); }
        catch (Exception e) { throw new IllegalStateException("Stored version vector is invalid JSON", e); }
    }
    private String write(Object value) { try { return json.writeValueAsString(value); } catch (Exception e) { throw new IllegalArgumentException("Cannot encode edit", e); } }
    public enum Status { CREATED, UPDATED, CONFLICTED, STALE, DUPLICATE }
    public record EditResult(Status status, VersionVector vector, String message) { }
}
