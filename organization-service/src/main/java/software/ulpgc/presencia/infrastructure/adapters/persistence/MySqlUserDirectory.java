package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.*;
import java.util.Optional;

public class MySqlUserDirectory implements UserDirectory {

    private static final String SELECT_ID_BY_DNI = "SELECT id FROM users WHERE dni = ?";

    private final PreparedStatement byIdentifier;

    private MySqlUserDirectory(Connection connection) throws SQLException {
        this.byIdentifier = connection.prepareStatement(SELECT_ID_BY_DNI);
    }

    public static MySqlUserDirectory createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlUserDirectory(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized Optional<String> personIdOf(String dni) {
        return Sql.query(() -> {
            byIdentifier.setString(1, dni);
            try (ResultSet resultSet = byIdentifier.executeQuery()) {
                if (!resultSet.next()) return Optional.empty();
                return Optional.of(resultSet.getString(1));
            }
        });
    }
}
