package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.ClockCode;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public final class ClockCodeRows {

    private ClockCodeRows() {}

    public static ClockCode toClockCode(ResultSet resultSet) throws SQLException {
        return new ClockCode(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getTimestamp(3).toInstant()
        );
    }

    public static void bind(PreparedStatement statement, ClockCode clockCode) throws SQLException {
        statement.setString(1, clockCode.organizationId());
        statement.setString(2, clockCode.code());
        statement.setTimestamp(3, Timestamp.from(clockCode.expiresAt()));
    }
}
