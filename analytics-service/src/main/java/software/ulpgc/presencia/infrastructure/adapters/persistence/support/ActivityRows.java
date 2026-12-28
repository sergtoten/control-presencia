package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.ActivityCount;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ActivityRows {

    private ActivityRows() {
    }

    public static void bind(PreparedStatement statement, ActivityCount row) throws SQLException {
        statement.setString(1, row.organizationId());
        statement.setObject(2, row.day());
        statement.setString(3, row.eventType());
        statement.setInt(4, row.total());
    }

    public static List<ActivityCount> all(ResultSet rows, String organizationId) throws SQLException {
        List<ActivityCount> counts = new ArrayList<>();
        while (rows.next()) counts.add(toCount(rows, organizationId));
        return counts;
    }

    private static ActivityCount toCount(ResultSet row, String organizationId) throws SQLException {
        return new ActivityCount(organizationId, row.getObject(1, LocalDate.class), row.getString(2), row.getInt(3));
    }
}
