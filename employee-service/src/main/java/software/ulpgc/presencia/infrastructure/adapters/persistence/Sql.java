package software.ulpgc.presencia.infrastructure.adapters.persistence;

import java.sql.SQLException;

final class Sql {

    interface Action {
        void run() throws SQLException;
    }

    interface Query<T> {
        T run() throws SQLException;
    }

    private Sql() {
    }

    static void execute(Action action) {
        try {
            action.run();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    static <T> T query(Query<T> query) {
        try {
            return query.run();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
