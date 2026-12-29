package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import java.sql.Connection;
import java.sql.SQLException;

public final class Transaction {

    private Transaction() {
    }

    public static void run(Connection connection, Sql.Action action) {
        try {
            connection.setAutoCommit(false);
            action.run();
            connection.commit();
        } catch (SQLException e) {
            rollback(connection);
            throw new RuntimeException(e);
        } finally {
            restoreAutoCommit(connection);
        }
    }

    private static void rollback(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private static void restoreAutoCommit(Connection connection) {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
