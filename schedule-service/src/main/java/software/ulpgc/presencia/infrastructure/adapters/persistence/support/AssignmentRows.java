package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.util.List;
import java.util.ArrayList;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public final class AssignmentRows {

    public static final String COLUMNS = "id, organization_id, person_id, schedule_id, kind, from_date, to_date, shift_name";

    private static final String PERIOD = "PERIOD";
    private static final String DAY = "DAY";

    private AssignmentRows() {
    }

    public static void bind(PreparedStatement statement, Assignment assignment) throws SQLException {
        statement.setString(1, assignment.assignmentId());
        statement.setString(2, assignment.organizationId());
        statement.setString(3, assignment.personId());
        statement.setString(4, assignment.scheduleId());
        switch (assignment) {
            case PeriodAssignment period -> bindPeriod(statement, period);
            case DayAssignment day -> bindDay(statement, day);
        }
    }

    public static Assignment toAssignment(ResultSet resultSet) throws SQLException {
        String id = resultSet.getString(1);
        String organizationId = resultSet.getString(2);
        String personId = resultSet.getString(3);
        String scheduleId = resultSet.getString(4);
        LocalDate from = resultSet.getDate(6).toLocalDate();
        LocalDate to = resultSet.getDate(7).toLocalDate();
        return DAY.equals(resultSet.getString(5))
                ? new DayAssignment(id, organizationId, personId, scheduleId, from, resultSet.getString(8))
                : new PeriodAssignment(id, organizationId, personId, scheduleId, from, to);
    }

    private static void bindPeriod(PreparedStatement statement, PeriodAssignment period) throws SQLException {
        statement.setString(5, PERIOD);
        statement.setDate(6, Date.valueOf(period.from()));
        statement.setDate(7, Date.valueOf(period.to()));
        statement.setString(8, null);
    }

    private static void bindDay(PreparedStatement statement, DayAssignment day) throws SQLException {
        statement.setString(5, DAY);
        statement.setDate(6, Date.valueOf(day.date()));
        statement.setDate(7, Date.valueOf(day.date()));
        statement.setString(8, day.shiftName());
    }

    public static void insert(PreparedStatement statement, Assignment assignment, String createdBy)
            throws SQLException {
        bind(statement, assignment);
        statement.setString(9, createdBy);
        statement.executeUpdate();
    }

    public static List<Assignment> all(ResultSet rows) throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        while (rows.next()) assignments.add(toAssignment(rows));
        return assignments;
    }
}
