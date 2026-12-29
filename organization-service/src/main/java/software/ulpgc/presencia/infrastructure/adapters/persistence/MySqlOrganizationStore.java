package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.OrganizationRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

public class MySqlOrganizationStore implements OrganizationStore {

    private static final int DUPLICATE_ENTRY = 1062;
    private static final String INSERT_ORGANIZATION =
            "INSERT INTO organizations (id, name, created_by, created_at) VALUES (?, ?, ?, ?)";
    private static final String FIND_ORGANIZATION =
            "SELECT id, name, created_by, created_at FROM organizations WHERE id = ?";

    private final PreparedStatement insert;
    private final PreparedStatement find;

    private MySqlOrganizationStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_ORGANIZATION);
        this.find = connection.prepareStatement(FIND_ORGANIZATION);
    }

    public static MySqlOrganizationStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlOrganizationStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized boolean save(Organization organization) {
        try {
            OrganizationRows.insertOrganization(insert, organization);
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_ENTRY) return false;
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Organization> findById(String organizationId) {
        return Sql.query(() -> OrganizationRows.read(find, organizationId));
    }
}