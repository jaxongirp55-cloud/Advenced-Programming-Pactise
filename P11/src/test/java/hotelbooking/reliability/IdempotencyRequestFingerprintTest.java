package hotelbooking.reliability;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class IdempotencyRequestFingerprintTest {
    @Test void sameCanonicalRequestHasSameDigest() { assertEquals(IdempotencyRequestFingerprint.sha256("Maya|R7|12-14"),IdempotencyRequestFingerprint.sha256("Maya|R7|12-14")); }
    @Test void changedRequestHasDifferentDigest() { assertNotEquals(IdempotencyRequestFingerprint.sha256("Maya|R7|12-14"),IdempotencyRequestFingerprint.sha256("Maya|R8|12-14")); }
    @Test void emptyRequestIsStillHashable() { assertEquals(64,IdempotencyRequestFingerprint.sha256("").length()); }
}
