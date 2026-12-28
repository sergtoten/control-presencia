package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.ActivityRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

class MySqlActivityStore {

    private static final String ADD =
            "INSERT INTO activity_mart (organization_id, day, event_type, total) VALUES (?, ?, ?, ?) AS new " +
                    "ON DUPLICATE KEY UPDATE total = activity_mart.total + new.total";
    private static final String BETWEEN =
            "SELECT day, event_type, total FROM activity_mart " +
                    "WHERE organization_id = ? AND day BETWEEN ? AND ? ORDER BY day, event_type";

    private final PreparedStatement add;
    private final PreparedStatement between;

    MySqlActivityStore(Connection connection) throws SQLException {
        this.add = connection.prepareStatement(ADD);
        this.between = connection.prepareStatement(BETWEEN);
    }

    void add(ActivityCount row) throws SQLException {
        ActivityRows.bind(add, row);
        add.executeUpdate();
    }

    List<ActivityCount> between(String organizationId, LocalDate from, LocalDate to) {
        return Sql.query(() -> {
            between.setString(1, organizationId);
            between.setObject(2, from);
            between.setObject(3, to);
            try (ResultSet resultSet = between.executeQuery()) {
                return ActivityRows.all(resultSet, organizationId);
            }
        });
    }
}
