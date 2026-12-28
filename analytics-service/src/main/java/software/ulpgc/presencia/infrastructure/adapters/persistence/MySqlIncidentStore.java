package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.IncidentRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

class MySqlIncidentStore {

    private static final String ADD =
            "INSERT INTO incident_mart (organization_id, person_id, month, type, total) VALUES (?, ?, ?, ?, ?) AS new " +
                    "ON DUPLICATE KEY UPDATE total = incident_mart.total + new.total";
    private static final String BETWEEN =
            "SELECT person_id, month, type, total FROM incident_mart " +
                    "WHERE organization_id = ? AND month BETWEEN ? AND ? ORDER BY month, person_id, type";

    private final PreparedStatement add;
    private final PreparedStatement between;

    MySqlIncidentStore(Connection connection) throws SQLException {
        this.add = connection.prepareStatement(ADD);
        this.between = connection.prepareStatement(BETWEEN);
    }

    void add(IncidentCount row) throws SQLException {
        IncidentRows.bind(add, row);
        add.executeUpdate();
    }

    List<IncidentCount> between(String organizationId, LocalDate from, LocalDate to) {
        return Sql.query(() -> {
            between.setString(1, organizationId);
            between.setString(2, YearMonth.from(from).toString());
            between.setString(3, YearMonth.from(to).toString());
            try (ResultSet resultSet = between.executeQuery()) {
                return IncidentRows.all(resultSet, organizationId);
            }
        });
    }
}
