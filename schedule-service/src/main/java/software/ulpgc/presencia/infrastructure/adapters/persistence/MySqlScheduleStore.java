package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.ScheduleRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MySqlScheduleStore implements ScheduleStore {

    private static final int DUPLICATE_ENTRY = 1062;
    private static final String COLUMNS = "id, name, organization_id, type, slots, days";
    private static final String INSERT_SCHEDULE =
            "INSERT INTO schedules (id, name, organization_id, type, slots, days, created_by, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
    private static final String FIND_SCHEDULE = "SELECT " + COLUMNS + " FROM schedules WHERE id = ?";
    private static final String FIND_BY_ORGANIZATION =
            "SELECT " + COLUMNS + " FROM schedules WHERE organization_id = ? ORDER BY name";

    private final PreparedStatement insert;
    private final PreparedStatement find;
    private final PreparedStatement byOrganization;

    private MySqlScheduleStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_SCHEDULE);
        this.find = connection.prepareStatement(FIND_SCHEDULE);
        this.byOrganization = connection.prepareStatement(FIND_BY_ORGANIZATION);
    }

    public static MySqlScheduleStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlScheduleStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized boolean save(Schedule schedule, String createdBy) {
        try {
            ScheduleRows.insert(insert, schedule, createdBy);
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_ENTRY) return false;
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Schedule> findBy(String scheduleId) {
        return Sql.query(() -> {
            find.setString(1, scheduleId);
            try (ResultSet resultSet = find.executeQuery()) {
                return resultSet.next() ? Optional.of(ScheduleRows.toSchedule(resultSet)) : Optional.empty();
            }
        });
    }

    @Override
    public synchronized List<Schedule> schedulesOf(String organizationId) {
        return Sql.query(() -> {
            byOrganization.setString(1, organizationId);
            try (ResultSet resultSet = byOrganization.executeQuery()) {
                return ScheduleRows.all(resultSet);
            }
        });
    }
}
