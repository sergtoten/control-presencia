package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class MySqlPunchStore implements PunchStore {

    private static final int DUPLICATE_KEY = 1062;
    private static final String INSERT_PUNCH =
            "INSERT INTO punches (id, organization_id, person_id, type, origin, occurred_at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String LAST_OF_PUNCH =
            "SELECT id, organization_id, person_id, type, occurred_at, origin FROM punches " +
                    "WHERE organization_id = ? AND person_id = ? ORDER BY occurred_at DESC LIMIT 1";

    private final PreparedStatement insert;
    private final PreparedStatement last;

    public static MySqlPunchStore create(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlPunchStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    private MySqlPunchStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_PUNCH);
        this.last = connection.prepareStatement(LAST_OF_PUNCH);
    }

    @Override
    public synchronized boolean save(Punch punch) {
        try {
            bind(punch);
            insert.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_KEY) return false;
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Punch> lastOf(String organizationId, String personId) {
        return Sql.query(() -> {
            last.setString(1, organizationId);
            last.setString(2, personId);
            try (ResultSet resultSet = last.executeQuery()) {
                return resultSet.next() ? Optional.of(toPunch(resultSet)) : Optional.empty();
            }
        });
    }

    private Punch toPunch(ResultSet resultSet) throws SQLException {
        return new Punch(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3),
                ClockType.valueOf(resultSet.getString(4)),
                resultSet.getTimestamp(5).toInstant(),
                ClockOrigin.valueOf(resultSet.getString(6))
        );
    }

    private void bind(Punch punch) throws SQLException {
        insert.setString(1, punch.punchId());
        insert.setString(2, punch.organizationId());
        insert.setString(3, punch.personId());
        insert.setString(4, punch.type().name());
        insert.setString(5, punch.origin().name());
        insert.setTimestamp(6, Timestamp.from(punch.occurredAt()));
    }
}
