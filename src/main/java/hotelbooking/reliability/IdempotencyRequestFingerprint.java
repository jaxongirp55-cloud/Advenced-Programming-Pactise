package hotelbooking.reliability;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
public final class IdempotencyRequestFingerprint {
    private IdempotencyRequestFingerprint() { }
    public static String sha256(String canonicalRequest) {
        if (canonicalRequest == null) throw new IllegalArgumentException("canonicalRequest is required");
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonicalRequest.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException("SHA-256 is required by the Java runtime", impossible); }
    }
}
