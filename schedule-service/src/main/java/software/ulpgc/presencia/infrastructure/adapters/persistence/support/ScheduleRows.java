package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleType;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class ScheduleRows {

    private ScheduleRows() {
    }

    public static void insert(PreparedStatement statement, Schedule schedule, String createdBy) throws SQLException {
        statement.setString(1, schedule.scheduleId());
        statement.setString(2, schedule.name());
        statement.setString(3, schedule.organizationId());
        statement.setString(4, schedule.type().name());
        statement.setString(5, SlotsJson.toJson(schedule.slots()));
        statement.setString(6, SlotsJson.daysToJson(schedule.days()));
        statement.setString(7, createdBy);
        statement.executeUpdate();
    }

    public static Schedule toSchedule(ResultSet resultSet) throws SQLException {
        return new Schedule(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3),
                ScheduleType.valueOf(resultSet.getString(4)),
                SlotsJson.slotsFrom(resultSet.getString(5)),
                SlotsJson.daysFrom(resultSet.getString(6))
        );
    }

    public static List<Schedule> all(ResultSet rows) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        while (rows.next()) schedules.add(toSchedule(rows));
        return schedules;
    }
}
