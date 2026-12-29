package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.MembershipRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MySqlMembershipStore implements MembershipStore {

    private static final String COLUMNS = "user_id, organization_id, role, joined_at";
    private static final String SAVE_MEMBERSHIP =
            "INSERT INTO memberships (" + COLUMNS + ") VALUES (?, ?, ?, ?) AS new ON DUPLICATE KEY UPDATE role = new.role";
    private static final String FIND_MEMBERSHIP =
            "SELECT " + COLUMNS + " FROM memberships WHERE user_id = ? AND organization_id = ?";
    private static final String DELETE_MEMBERSHIP =
            "DELETE FROM memberships WHERE user_id = ? AND organization_id = ?";
    private static final String FIND_BY_ORGANIZATION =
            "SELECT " + COLUMNS + " FROM memberships WHERE organization_id = ?";
    private static final String FIND_BY_PERSON =
            "SELECT " + COLUMNS + " FROM memberships WHERE user_id = ?";

    private final PreparedStatement save;
    private final PreparedStatement find;
    private final PreparedStatement delete;
    private final PreparedStatement byOrganization;
    private final PreparedStatement byPerson;

    private MySqlMembershipStore(Connection connection) throws SQLException {
        this.save = connection.prepareStatement(SAVE_MEMBERSHIP);
        this.find = connection.prepareStatement(FIND_MEMBERSHIP);
        this.delete = connection.prepareStatement(DELETE_MEMBERSHIP);
        this.byOrganization = connection.prepareStatement(FIND_BY_ORGANIZATION);
        this.byPerson = connection.prepareStatement(FIND_BY_PERSON);
    }

    public static MySqlMembershipStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlMembershipStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized void save(Membership membership) {
        Sql.execute(() -> {
            MembershipRows.write(save, membership);
        });
    }

    @Override
    public synchronized Optional<Membership> find(String personId, String organizationId) {
        return Sql.query(() -> {
            find.setString(1, personId);
            find.setString(2, organizationId);
            try (ResultSet resultSet = find.executeQuery()) {
                return resultSet.next() ? Optional.of(MembershipRows.toMembership(resultSet)) : Optional.empty();
            }
        });
    }

    @Override
    public synchronized void delete(String personId, String organizationId) {
        Sql.execute(() -> {
            MembershipRows.deleteBind(delete, personId, organizationId);
        });
    }

    @Override
    public synchronized List<Membership> membersOf(String organizationId) {
        return MembershipRows.listOf(byOrganization, organizationId);
    }

    @Override
    public synchronized List<Membership> membershipsOf(String personId) {
        return MembershipRows.listOf(byPerson, personId);
    }
}
