package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;

import java.sql.*;
import java.util.Optional;

public class MySqlUserDirectory implements UserDirectory {

    private static final String SELECT_BY_ID = "SELECT dni, name, email FROM users WHERE id = ?";

    private final PreparedStatement byId;

    private MySqlUserDirectory(Connection connection) throws SQLException {
        this.byId = connection.prepareStatement(SELECT_BY_ID);
    }

    public static MySqlUserDirectory createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlUserDirectory(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized Optional<User> findBy(String personId) {
        return Sql.query(() -> {
            byId.setString(1, personId);
            try (ResultSet resultSet = byId.executeQuery()) {
                return !resultSet.next() ?  Optional.empty() : toUser(resultSet, personId);
            }
        });
    }

    private Optional<User> toUser(ResultSet resultSet, String personId) throws SQLException {
        return Optional.of(new User(personId,
                resultSet.getString("dni"),
                resultSet.getString("name"),
                resultSet.getString("email")));
    }
}
