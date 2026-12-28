package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.IncidentCount;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class IncidentRows {

    private IncidentRows() {
    }

    public static void bind(PreparedStatement statement, IncidentCount row) throws SQLException {
        statement.setString(1, row.organizationId());
        statement.setString(2, row.personId());
        statement.setString(3, row.month().toString());
        statement.setString(4, row.type());
        statement.setInt(5, row.total());
    }

    public static List<IncidentCount> all(ResultSet rows, String organizationId) throws SQLException {
        List<IncidentCount> counts = new ArrayList<>();
        while (rows.next()) counts.add(toCount(rows, organizationId));
        return counts;
    }

    private static IncidentCount toCount(ResultSet row, String organizationId) throws SQLException {
        return new IncidentCount(organizationId, row.getString(1), YearMonth.parse(row.getString(2)),
                row.getString(3), row.getInt(4));
    }
}
