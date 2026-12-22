package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.ClockCode;
import software.ulpgc.presencia.application.ports.persistence.ClockCodeStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class MySqlClockCodeStore implements ClockCodeStore {

    private static final int DUPLICATE_KEY = 1062;
    private static final String INSERT_CODE =
            "INSERT INTO clock_codes (organization_id, code, expires_at) VALUES (?, ?, ?)";
    private static final String FIND_CODE =
            "SELECT code, organization_id, expires_at FROM clock_codes WHERE organization_id = ? AND code = ?";
    private static final String DELETE_CODE =
            "DELETE FROM clock_codes WHERE organization_id = ? AND code = ?";

    private final PreparedStatement insert;
    private final PreparedStatement findById;
    private final PreparedStatement delete;

    public static MySqlClockCodeStore create(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlClockCodeStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    private MySqlClockCodeStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_CODE);
        this.findById = connection.prepareStatement(FIND_CODE);
        this.delete = connection.prepareStatement(DELETE_CODE);
    }

    @Override
    public synchronized boolean save(ClockCode clockCode) {
        try {
            bind(clockCode);
            insert.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_KEY) return false;
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized ClockCode findBy(String organizationId, String code) {
        return Sql.query(() -> {
            findById.setString(1, organizationId);
            findById.setString(2, code);
            try (ResultSet resultSet = findById.executeQuery()) {
                return resultSet.next() ? toClockCode(resultSet) : null;
            }
        });
    }

    @Override
    public synchronized void delete(String organizationId, String code) {
        Sql.execute(() -> {
            delete.setString(1, organizationId);
            delete.setString(2, code);
            delete.executeUpdate();
        });
    }

    private ClockCode toClockCode(ResultSet resultSet) throws SQLException {
        return new ClockCode(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getTimestamp(3).toInstant()
        );
    }

    private void bind(ClockCode clockCode) throws SQLException {
        insert.setString(1, clockCode.organizationId());
        insert.setString(2, clockCode.code());
        insert.setTimestamp(3, Timestamp.from(clockCode.expiresAt()));
    }
}
