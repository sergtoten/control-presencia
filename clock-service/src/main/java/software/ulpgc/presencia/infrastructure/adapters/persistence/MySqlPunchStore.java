package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.PunchRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class MySqlPunchStore implements PunchStore {

    private static final int DUPLICATE_KEY = 1062;
    private static final String INSERT_PUNCH =
            "INSERT INTO punches (id, organization_id, person_id, type, origin, occurred_at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String LAST_OF_PUNCH =
            "SELECT id, organization_id, person_id, type, occurred_at, origin FROM punches " +
                    "WHERE organization_id = ? AND person_id = ? ORDER BY occurred_at DESC LIMIT 1";

    private static final String PUNCHES_BETWEEN =
            "SELECT id, organization_id, person_id, type, occurred_at, origin FROM punches " +
                    "WHERE organization_id = ? AND person_id = ? AND occurred_at >= ? AND occurred_at < ? " +
                    "ORDER BY occurred_at";

    private final PreparedStatement insert;
    private final PreparedStatement last;
    private final PreparedStatement between;

    public static MySqlPunchStore create(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlPunchStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    private MySqlPunchStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_PUNCH);
        this.last = connection.prepareStatement(LAST_OF_PUNCH);
        this.between = connection.prepareStatement(PUNCHES_BETWEEN);
    }

    @Override
    public synchronized boolean save(Punch punch) {
        try {
            PunchRows.bind(insert, punch);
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
                return PunchRows.first(resultSet);
            }
        });
    }

    @Override
    public synchronized List<Punch> punchOf(String organizationId, String personId, Instant from, Instant to) {
        return Sql.query(() -> {
            PunchRows.bindBetween(between, organizationId, personId, from, to);
            try (ResultSet resultSet = between.executeQuery()) {
                return PunchRows.all(resultSet);
            }
        });
    }
}
