package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import java.sql.SQLException;

public final class Sql {

    public interface Action {
        void run() throws SQLException;
    }

    public interface Query<T> {
        T run() throws SQLException;
    }

    private Sql() {
    }

    public static void execute(Action action) {
        try {
            action.run();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T query(Query<T> query) {
        try {
            return query.run();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
