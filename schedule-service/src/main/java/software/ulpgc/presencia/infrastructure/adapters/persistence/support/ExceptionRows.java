package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.ScheduleException;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ExceptionRows {

    private ExceptionRows() {
    }

    public static void insert(PreparedStatement statement, ScheduleException exception, String createdBy)
            throws SQLException {
        statement.setString(1, exception.exceptionId());
        statement.setString(2, exception.organizationId());
        statement.setString(3, exception.personId().orElse(null));
        statement.setDate(4, Date.valueOf(exception.date()));
        statement.setString(5, SlotsJson.toJson(exception.slots()));
        statement.setString(6, createdBy);
        statement.executeUpdate();
    }

    public static ScheduleException toException(ResultSet resultSet) throws SQLException {
        return new ScheduleException(
                resultSet.getString(1),
                resultSet.getString(2),
                Optional.ofNullable(resultSet.getString(3)),
                resultSet.getDate(4).toLocalDate(),
                SlotsJson.slotsFrom(resultSet.getString(5))
        );
    }

    public static List<ScheduleException> all(ResultSet rows) throws SQLException {
        List<ScheduleException> exceptions = new ArrayList<>();
        while (rows.next()) exceptions.add(toException(rows));
        return exceptions;
    }
}
