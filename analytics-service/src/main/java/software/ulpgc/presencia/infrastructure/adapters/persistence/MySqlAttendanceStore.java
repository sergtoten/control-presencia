package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.AttendanceRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

class MySqlAttendanceStore {

    private static final String ADD =
            "INSERT INTO attendance_mart (organization_id, person_id, day, entries, exits, qr_punches, code_punches, rejected) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?) AS new ON DUPLICATE KEY UPDATE " +
                    "entries = attendance_mart.entries + new.entries, exits = attendance_mart.exits + new.exits, " +
                    "qr_punches = attendance_mart.qr_punches + new.qr_punches, " +
                    "code_punches = attendance_mart.code_punches + new.code_punches, " +
                    "rejected = attendance_mart.rejected + new.rejected";
    private static final String BETWEEN =
            "SELECT person_id, day, entries, exits, qr_punches, code_punches, rejected FROM attendance_mart " +
                    "WHERE organization_id = ? AND day BETWEEN ? AND ? ORDER BY day, person_id";

    private final PreparedStatement add;
    private final PreparedStatement between;

    MySqlAttendanceStore(Connection connection) throws SQLException {
        this.add = connection.prepareStatement(ADD);
        this.between = connection.prepareStatement(BETWEEN);
    }

    void add(AttendanceDay row) throws SQLException {
        AttendanceRows.bind(add, row);
        add.executeUpdate();
    }

    List<AttendanceDay> between(String organizationId, LocalDate from, LocalDate to) {
        return Sql.query(() -> {
            between.setString(1, organizationId);
            between.setObject(2, from);
            between.setObject(3, to);
            try (ResultSet resultSet = between.executeQuery()) {
                return AttendanceRows.all(resultSet, organizationId);
            }
        });
    }
}
