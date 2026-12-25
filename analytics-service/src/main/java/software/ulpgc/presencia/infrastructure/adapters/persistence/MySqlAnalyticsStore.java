package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MySqlAnalyticsStore implements AnalyticsStore {

    private interface Row<T> {
        T read(ResultSet result) throws SQLException;
    }

    private final Connection connection;

    private MySqlAnalyticsStore(Connection connection) {
        this.connection = connection;
    }

    public static MySqlAnalyticsStore create(String url, String user, String password) throws SQLException {
        return new MySqlAnalyticsStore(DriverManager.getConnection(url, user, password));
    }

    @Override
    public synchronized Set<String> processedEventIds() {
        return new HashSet<>(query("SELECT event_id FROM processed_events", result -> result.getString(1)));
    }

    @Override
    public synchronized void apply(String eventId, MartChanges changes) {
        try {
            connection.setAutoCommit(false);
            try {
                write(eventId, changes);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot update the marts", e);
        }
    }

    private void write(String eventId, MartChanges changes) throws SQLException {
        execute("INSERT INTO processed_events (event_id) VALUES (?)", eventId);
        for (AttendanceDay row : changes.attendance()) {
            execute("INSERT INTO attendance_mart (organization_id, person_id, day, entries, exits, qr_punches, "
                            + "code_punches, rejected) VALUES (?, ?, ?, ?, ?, ?, ?, ?) AS new ON DUPLICATE KEY UPDATE "
                            + "entries = attendance_mart.entries + new.entries, exits = attendance_mart.exits + new.exits, "
                            + "qr_punches = attendance_mart.qr_punches + new.qr_punches, "
                            + "code_punches = attendance_mart.code_punches + new.code_punches, "
                            + "rejected = attendance_mart.rejected + new.rejected",
                    row.organizationId(), row.personId(), row.day(), row.entries(), row.exits(),
                    row.qrPunches(), row.codePunches(), row.rejected());
        }
        for (ActivityCount row : changes.activity()) {
            execute("INSERT INTO activity_mart (organization_id, day, event_type, total) VALUES (?, ?, ?, ?) AS new "
                            + "ON DUPLICATE KEY UPDATE total = activity_mart.total + new.total",
                    row.organizationId(), row.day(), row.eventType(), row.total());
        }
        for (IncidentCount row : changes.incidents()) {
            execute("INSERT INTO incident_mart (organization_id, person_id, month, type, total) VALUES (?, ?, ?, ?, ?) "
                            + "AS new ON DUPLICATE KEY UPDATE total = incident_mart.total + new.total",
                    row.organizationId(), row.personId(), row.month().toString(), row.type(), row.total());
        }
    }

    @Override
    public synchronized List<AttendanceDay> attendance(String organizationId, LocalDate from, LocalDate to) {
        return query("SELECT person_id, day, entries, exits, qr_punches, code_punches, rejected FROM attendance_mart "
                        + "WHERE organization_id = ? AND day BETWEEN ? AND ? ORDER BY day, person_id",
                result -> new AttendanceDay(organizationId, result.getString(1), result.getObject(2, LocalDate.class),
                        result.getInt(3), result.getInt(4), result.getInt(5), result.getInt(6), result.getInt(7)),
                organizationId, from, to);
    }

    @Override
    public synchronized List<ActivityCount> activity(String organizationId, LocalDate from, LocalDate to) {
        return query("SELECT day, event_type, total FROM activity_mart "
                        + "WHERE organization_id = ? AND day BETWEEN ? AND ? ORDER BY day, event_type",
                result -> new ActivityCount(organizationId, result.getObject(1, LocalDate.class),
                        result.getString(2), result.getInt(3)),
                organizationId, from, to);
    }

    @Override
    public synchronized List<IncidentCount> incidents(String organizationId, LocalDate from, LocalDate to) {
        return query("SELECT person_id, month, type, total FROM incident_mart "
                        + "WHERE organization_id = ? AND month BETWEEN ? AND ? ORDER BY month, person_id, type",
                result -> new IncidentCount(organizationId, result.getString(1), YearMonth.parse(result.getString(2)),
                        result.getString(3), result.getInt(4)),
                organizationId, YearMonth.from(from).toString(), YearMonth.from(to).toString());
    }

    private void execute(String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = prepare(sql, values)) {
            statement.executeUpdate();
        }
    }

    private <T> List<T> query(String sql, Row<T> row, Object... values) {
        try (PreparedStatement statement = prepare(sql, values); ResultSet result = statement.executeQuery()) {
            List<T> rows = new ArrayList<>();
            while (result.next()) rows.add(row.read(result));
            return rows;
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot read the marts", e);
        }
    }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
        return statement;
    }
}
