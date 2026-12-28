package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class MySqlAnalyticsStore implements AnalyticsStore {

    private final Connection connection;
    private final MySqlProcessedEventStore processed;
    private final MySqlAttendanceStore attendance;
    private final MySqlActivityStore activity;
    private final MySqlIncidentStore incidents;

    private MySqlAnalyticsStore(Connection connection) throws SQLException {
        this.connection = connection;
        this.processed = new MySqlProcessedEventStore(connection);
        this.attendance = new MySqlAttendanceStore(connection);
        this.activity = new MySqlActivityStore(connection);
        this.incidents = new MySqlIncidentStore(connection);
    }

    public static MySqlAnalyticsStore create(String url, String user, String password) throws SQLException {
        return new MySqlAnalyticsStore(DriverManager.getConnection(url, user, password));
    }

    @Override
    public synchronized Set<String> processedEventIds() {
        return processed.ids();
    }

    @Override
    public synchronized void apply(String eventId, MartChanges changes) {
        try {
            connection.setAutoCommit(false);
            processed.add(eventId);
            write(changes);
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        } finally {
            restoreAutoCommit();
        }
    }

    @Override
    public synchronized List<AttendanceDay> attendance(String organizationId, LocalDate from, LocalDate to) {
        return attendance.between(organizationId, from, to);
    }

    @Override
    public synchronized List<ActivityCount> activity(String organizationId, LocalDate from, LocalDate to) {
        return activity.between(organizationId, from, to);
    }

    @Override
    public synchronized List<IncidentCount> incidents(String organizationId, LocalDate from, LocalDate to) {
        return incidents.between(organizationId, from, to);
    }

    private void write(MartChanges changes) throws SQLException {
        for (AttendanceDay row : changes.attendance()) attendance.add(row);
        for (ActivityCount row : changes.activity()) activity.add(row);
        for (IncidentCount row : changes.incidents()) incidents.add(row);
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void restoreAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
