package hotelbooking.reliability;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
class VersionVectorTest {
    @Test void identicalVectorsAreEqual() { assertEquals(VersionVector.Relation.EQUAL,new VersionVector(Map.of("a",1L)).compare(new VersionVector(Map.of("a",1L)))); }
    @Test void higherCounterIsAfter() { assertEquals(VersionVector.Relation.AFTER,new VersionVector(Map.of("a",2L)).compare(new VersionVector(Map.of("a",1L)))); }
    @Test void missingNodeIsBefore() { assertEquals(VersionVector.Relation.BEFORE,new VersionVector(Map.of("a",1L)).compare(new VersionVector(Map.of("a",1L,"b",1L)))); }
    @Test void independentChangesAreConcurrent() { assertEquals(VersionVector.Relation.CONCURRENT,new VersionVector(Map.of("a",1L)).compare(new VersionVector(Map.of("b",1L)))); }
    @Test void mergeTakesMaximumPerNode() { assertEquals(Map.of("a",3L,"b",4L),new VersionVector(Map.of("a",3L)).merge(new VersionVector(Map.of("a",2L,"b",4L))).counters()); }
    @Test void incrementChangesOnlyNamedNode() { assertEquals(Map.of("a",2L,"b",4L),new VersionVector(Map.of("a",1L,"b",4L)).increment("a").counters()); }
}
