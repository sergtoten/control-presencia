package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.SlotsJson;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlScheduleExceptionStore implements ScheduleExceptionStore {

    private static final String COLUMNS = "id, organization_id, person_id, date, slots";
    private static final String INSERT_EXCEPTION =
            "INSERT INTO schedule_exceptions (id, organization_id, person_id, date, slots, created_by, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
    private static final String FIND_EXCEPTION = "SELECT " + COLUMNS + " FROM schedule_exceptions WHERE id = ?";
    private static final String FIND_ON_DATE =
            "SELECT " + COLUMNS + " FROM schedule_exceptions WHERE organization_id = ? AND date = ?";
    private static final String DELETE_EXCEPTION = "DELETE FROM schedule_exceptions WHERE id = ?";

    private final PreparedStatement insert;
    private final PreparedStatement find;
    private final PreparedStatement onDate;
    private final PreparedStatement delete;

    private MySqlScheduleExceptionStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_EXCEPTION);
        this.find = connection.prepareStatement(FIND_EXCEPTION);
        this.onDate = connection.prepareStatement(FIND_ON_DATE);
        this.delete = connection.prepareStatement(DELETE_EXCEPTION);
    }

    public static MySqlScheduleExceptionStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlScheduleExceptionStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized void save(ScheduleException exception, String createdBy) {
        Sql.execute(() -> {
            insert.setString(1, exception.exceptionId());
            insert.setString(2, exception.organizationId());
            insert.setString(3, exception.personId().orElse(null));
            insert.setDate(4, Date.valueOf(exception.date()));
            insert.setString(5, SlotsJson.toJson(exception.slots()));
            insert.setString(6, createdBy);
            insert.executeUpdate();
        });
    }

    @Override
    public synchronized Optional<ScheduleException> findBy(String exceptionId) {
        return Sql.query(() -> {
            find.setString(1, exceptionId);
            try (ResultSet resultSet = find.executeQuery()) {
                return resultSet.next() ? Optional.of(toException(resultSet)) : Optional.empty();
            }
        });
    }

    @Override
    public synchronized List<ScheduleException> exceptionsOn(String organizationId, LocalDate date) {
        return Sql.query(() -> {
            onDate.setString(1, organizationId);
            onDate.setDate(2, Date.valueOf(date));
            try (ResultSet resultSet = onDate.executeQuery()) {
                List<ScheduleException> exceptions = new ArrayList<>();
                while (resultSet.next()) exceptions.add(toException(resultSet));
                return exceptions;
            }
        });
    }

    @Override
    public synchronized void delete(String exceptionId) {
        Sql.execute(() -> {
            delete.setString(1, exceptionId);
            delete.executeUpdate();
        });
    }

    private ScheduleException toException(ResultSet resultSet) throws SQLException {
        return new ScheduleException(
                resultSet.getString(1),
                resultSet.getString(2),
                Optional.ofNullable(resultSet.getString(3)),
                resultSet.getDate(4).toLocalDate(),
                SlotsJson.slotsFrom(resultSet.getString(5))
        );
    }
}
