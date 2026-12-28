package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import java.sql.SQLException;

public final class Sql {

    public interface Query<T> {
        T run() throws SQLException;
    }

    private Sql() {
    }

    public static <T> T query(Query<T> query) {
        try {
            return query.run();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
