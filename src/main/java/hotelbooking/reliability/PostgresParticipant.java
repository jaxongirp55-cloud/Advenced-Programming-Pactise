package hotelbooking.reliability;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.function.Consumer;

/** P12b JDBC participant. The callback performs local SQL before PREPARE TRANSACTION. */
public class PostgresParticipant implements Participant {
    private final String name;
    private final DataSource dataSource;
    private final Consumer<Connection> work;
    public PostgresParticipant(String name, DataSource dataSource, Consumer<Connection> work) {
        this.name = Objects.requireNonNull(name); this.dataSource = Objects.requireNonNull(dataSource); this.work = Objects.requireNonNull(work);
    }
    @Override public String name() { return name; }
    @Override public boolean prepare(String gid) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            work.accept(connection);
            try (Statement statement = connection.createStatement()) { statement.execute("PREPARE TRANSACTION '" + safeGid(gid) + "'"); }
            return true;
        } catch (SQLException | RuntimeException failure) { return false; }
    }
    @Override public void commitPrepared(String gid) { executePrepared("COMMIT PREPARED", gid); }
    @Override public void rollbackPrepared(String gid) { executePrepared("ROLLBACK PREPARED", gid); }
    private void executePrepared(String command, String gid) {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            connection.setAutoCommit(true);
            statement.execute(command + " '" + safeGid(gid) + "'");
        } catch (SQLException ex) {
            // PostgreSQL reports an error when a prepared transaction is already gone; callers should reconcile it.
            if (!ex.getMessage().toLowerCase().contains("does not exist")) throw new IllegalStateException(command + " failed for " + gid, ex);
        }
    }
    private static String safeGid(String value) {
        if (!value.matches("[A-Za-z0-9_-]{1,180}")) throw new IllegalArgumentException("Unsafe prepared transaction id");
        return value;
    }
}
