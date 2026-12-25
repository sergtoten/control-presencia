package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Incident;
import software.ulpgc.presencia.application.ports.persistence.IncidentStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.IncidentRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MySqlIncidentStore implements IncidentStore {

    private static final String INSERT_INCIDENT = "INSERT INTO incidents (id, organization_id, person_id, date, type, description, registered_by, registered_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String FIND_INCIDENT = "SELECT * FROM incidents WHERE id = ?";

    private static final String FIND_ALL_INCIDENTS =
            "SELECT * FROM incidents WHERE organization_id = ? AND person_id = ? AND date BETWEEN ? AND ? " +
            "ORDER BY date, registered_at";

    private static final int DUPLICATE_KEY = 1062;
    private final Connection connection;
    private final PreparedStatement insert;
    private final PreparedStatement findIncident;
    private final PreparedStatement findAllIncidents;

    public static MySqlIncidentStore create(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlIncidentStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    private MySqlIncidentStore(Connection connection) throws SQLException {
        this.connection = connection;
        insert = connection.prepareStatement(INSERT_INCIDENT);
        findIncident = connection.prepareStatement(FIND_INCIDENT);
        findAllIncidents = connection.prepareStatement(FIND_ALL_INCIDENTS);
    }

    @Override
    public synchronized boolean save(Incident incident) {
        try {
            IncidentRows.bind(insert, incident);
            insert.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_KEY) return false;
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Incident> findBy(String id) {
        return Sql.query(() -> {
            findIncident.setString(1, id);
            try (ResultSet resultSet = findIncident.executeQuery()) {
                return IncidentRows.first(resultSet);
            }
        });
    }

    @Override
    public synchronized List<Incident> incidentsOf(String organizationId, String personId, LocalDate from, LocalDate to) {
        return Sql.query(() -> {
            IncidentRows.bindBetween(findAllIncidents, organizationId, personId, from, to);
            try (ResultSet resultSet = findAllIncidents.executeQuery()) {
                return IncidentRows.all(resultSet);
            }
        });
    }
}
