package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.AttendanceDay;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class AttendanceRows {

    private AttendanceRows() {
    }

    public static void bind(PreparedStatement statement, AttendanceDay row) throws SQLException {
        statement.setString(1, row.organizationId());
        statement.setString(2, row.personId());
        statement.setObject(3, row.day());
        statement.setInt(4, row.entries());
        statement.setInt(5, row.exits());
        statement.setInt(6, row.qrPunches());
        statement.setInt(7, row.codePunches());
        statement.setInt(8, row.rejected());
    }

    public static List<AttendanceDay> all(ResultSet rows, String organizationId) throws SQLException {
        List<AttendanceDay> days = new ArrayList<>();
        while (rows.next()) days.add(toAttendance(rows, organizationId));
        return days;
    }

    private static AttendanceDay toAttendance(ResultSet row, String organizationId) throws SQLException {
        return new AttendanceDay(
                organizationId,
                row.getString(1),
                row.getObject(2, LocalDate.class),
                row.getInt(3),
                row.getInt(4),
                row.getInt(5),
                row.getInt(6),
                row.getInt(7));
    }
}
