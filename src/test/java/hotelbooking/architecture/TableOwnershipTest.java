package hotelbooking.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * P14 table ownership guard. It reports the exact source path that violates
 * the rule, so a forbidden SQL reach cannot silently return in a later change.
 */
class TableOwnershipTest {
    private static final Pattern TABLE_REFERENCE = Pattern.compile(
            "(?i)\\b(?:FROM|INTO|UPDATE|JOIN)\\s+([a-z_][a-z0-9_]*\\.)?([a-z_][a-z0-9_]*)\\b");
    private static final List<String> NOTIFICATIONS_TABLES =
            List.of("emails", "notification_deliveries");

    @Test
    void onlyNotificationsMayTouchNotificationsOwnedTables() throws IOException {
        Path root = productionSourceRoot();
        List<String> violations = new ArrayList<>();

        try (Stream<Path> files = Files.walk(root)) {
            files.filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        String relative = root.relativize(path).toString().replace('\\\\', '/');
                        boolean notificationsModule = relative.contains("/notifications/")
                                || relative.startsWith("hotelbooking/notifications/");
                        String source;
                        try {
                            source = Files.readString(path);
                        } catch (IOException exception) {
                            throw new IllegalStateException("Cannot read " + path, exception);
                        }

                        Matcher matcher = TABLE_REFERENCE.matcher(source);
                        while (matcher.find()) {
                            String schema = matcher.group(1);
                            String table = matcher.group(2).toLowerCase();
                            if (NOTIFICATIONS_TABLES.contains(table)) {
                                if (!notificationsModule) {
                                    violations.add(root.relativize(path) + " references "
                                            + (schema == null ? table : schema + table));
                                } else if (!"notifications.".equalsIgnoreCase(schema)) {
                                    violations.add(root.relativize(path) + " uses unqualified "
                                            + table + " inside Notifications");
                                }
                            }
                        }
                    });
        }

        assertTrue(violations.isEmpty(),
                "Only Notifications may access notifications-owned tables. Violations: " + violations);
    }

    @Test
    void notificationsSqlMustStayInsideItsOwnSchema() throws IOException {
        Path root = productionSourceRoot();
        List<String> violations = new ArrayList<>();
        Path notifications = root.resolve("hotelbooking/notifications");

        try (Stream<Path> files = Files.walk(notifications)) {
            files.filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        String source;
                        try {
                            source = Files.readString(path);
                        } catch (IOException exception) {
                            throw new IllegalStateException("Cannot read " + path, exception);
                        }
                        Matcher matcher = TABLE_REFERENCE.matcher(source);
                        while (matcher.find()) {
                            String schema = matcher.group(1);
                            if (schema != null && !"notifications.".equalsIgnoreCase(schema)) {
                                violations.add(root.relativize(path) + " references non-owned schema " + schema);
                            }
                            if (schema == null) {
                                violations.add(root.relativize(path) + " has unqualified SQL table "
                                        + matcher.group(2));
                            }
                        }
                    });
        }

        assertTrue(violations.isEmpty(),
                "Notifications may access only fully-qualified notifications.* tables. Violations: " + violations);
    }

    private static Path productionSourceRoot() {
        Path root = Path.of("src/main/java");
        if (Files.isDirectory(root)) return root;
        Path parentRoot = Path.of("../src/main/java");
        if (Files.isDirectory(parentRoot)) return parentRoot;
        throw new IllegalStateException("Could not locate integrated source root from " + Path.of("").toAbsolutePath());
    }
}
