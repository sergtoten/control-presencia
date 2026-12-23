package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PunchRows {

    private PunchRows() {}

    public static void bind(PreparedStatement statement, Punch punch) throws SQLException {
        statement.setString(1, punch.punchId());
        statement.setString(2, punch.organizationId());
        statement.setString(3, punch.personId());
        statement.setString(4, punch.type().name());
        statement.setString(5, punch.origin().name());
        statement.setTimestamp(6, Timestamp.from(punch.occurredAt()));
    }

    public static void bindBetween(PreparedStatement statement, String organizationId, String personId, Instant from, Instant to) throws SQLException {
        statement.setString(1, organizationId);
        statement.setString(2, personId);
        statement.setTimestamp(3, Timestamp.from(from));
        statement.setTimestamp(4, Timestamp.from(to));
    }

    public static Optional<Punch> first(ResultSet rows) throws SQLException {
        return rows.next() ? Optional.of(toPunch(rows)) : Optional.empty();
    }

    public static List<Punch> all(ResultSet rows) throws SQLException {
        List<Punch> punches = new ArrayList<>();
        while (rows.next()) punches.add(toPunch(rows));
        return punches;
    }

    private static Punch toPunch(ResultSet row) throws SQLException {
        return new Punch(
                row.getString(1),
                row.getString(2),
                row.getString(3),
                ClockType.valueOf(row.getString(4)),
                row.getTimestamp(5).toInstant(),
                ClockOrigin.valueOf(row.getString(6)));
    }
}
