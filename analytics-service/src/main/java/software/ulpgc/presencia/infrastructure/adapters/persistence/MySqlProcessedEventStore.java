package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

class MySqlProcessedEventStore {

    private static final String INSERT_ID = "INSERT INTO processed_events (event_id) VALUES (?)";
    private static final String FIND_IDS = "SELECT event_id FROM processed_events";

    private final PreparedStatement insert;
    private final PreparedStatement find;

    MySqlProcessedEventStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_ID);
        this.find = connection.prepareStatement(FIND_IDS);
    }

    void add(String eventId) throws SQLException {
        insert.setString(1, eventId);
        insert.executeUpdate();
    }

    Set<String> ids() {
        return Sql.query(() -> {
            try (ResultSet resultSet = find.executeQuery()) {
                return toIds(resultSet);
            }
        });
    }

    private Set<String> toIds(ResultSet resultSet) throws SQLException {
        Set<String> ids = new HashSet<>();
        while (resultSet.next()) ids.add(resultSet.getString(1));
        return ids;
    }
}
