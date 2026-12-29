package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public final class MembershipRows {

    public static void write(PreparedStatement statement, Membership membership) throws SQLException {
        statement.setString(1, membership.personId());
        statement.setString(2, membership.organizationId());
        statement.setString(3, membership.role().name());
        statement.setTimestamp(4, Timestamp.from(membership.joinedAt()));
        statement.executeUpdate();
    }

    public static void deleteBind(PreparedStatement statement, String personId, String organizationId) throws SQLException {
        statement.setString(1, personId);
        statement.setString(2, organizationId);
        statement.executeUpdate();
    }
    public static List<Membership> listOf(PreparedStatement statement, String parameter) {
        return Sql.query(() -> {
            statement.setString(1, parameter);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Membership> memberships = new ArrayList<>();
                while (resultSet.next()) memberships.add(toMembership(resultSet));
                return memberships;
            }
        });
    }

    public static Membership toMembership(ResultSet resultSet) throws SQLException {
        return new Membership(
                resultSet.getString(1),
                resultSet.getString(2),
                Role.valueOf(resultSet.getString(3)),
                resultSet.getTimestamp(4).toInstant()
        );
    }
}
