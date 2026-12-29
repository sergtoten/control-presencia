package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.Organization;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public final class OrganizationRows {

    public static Optional<Organization> read(PreparedStatement statement, String organizationId) throws SQLException {
        statement.setString(1, organizationId);
        try (ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? Optional.of(toOrganization(resultSet)) : Optional.empty();
        }
    }

    public static void insertOrganization(PreparedStatement statement, Organization organization) throws SQLException {
        statement.setString(1, organization.organizationId());
        statement.setString(2, organization.name());
        statement.setString(3, organization.createdBy());
        statement.setTimestamp(4, Timestamp.from(organization.createdAt()));
        statement.executeUpdate();
    }

    private static Organization toOrganization(ResultSet resultSet) throws SQLException {
        return new Organization(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3),
                resultSet.getTimestamp(4).toInstant()
        );
    }

}
