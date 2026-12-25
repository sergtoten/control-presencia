package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.Incident;
import software.ulpgc.presencia.application.model.IncidentType;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class IncidentRows {

    private IncidentRows() {}

    public static void bind(PreparedStatement statement, Incident incident) throws SQLException {
        statement.setString(1, incident.id());
        statement.setString(2, incident.organizationId());
        statement.setString(3, incident.personId());
        statement.setDate(4, Date.valueOf(incident.date()));
        statement.setString(5, incident.type().name());
        statement.setString(6, incident.description());
        statement.setString(7, incident.registeredBy());
        statement.setTimestamp(8, Timestamp.from(incident.registeredAt()));
    }

    public static void bindBetween(PreparedStatement statement, String organizationId, String personId,
                                   LocalDate from, LocalDate to) throws SQLException {
        statement.setString(1, organizationId);
        statement.setString(2, personId);
        statement.setDate(3, Date.valueOf(from));
        statement.setDate(4, Date.valueOf(to));
    }

    public static Optional<Incident> first(ResultSet rows) throws SQLException {
        return rows.next() ? Optional.of(toIncident(rows)) : Optional.empty();
    }

    public static List<Incident> all(ResultSet rows) throws SQLException {
        List<Incident> incidents = new ArrayList<>();
        while (rows.next()) incidents.add(toIncident(rows));
        return incidents;
    }

    private static Incident toIncident(ResultSet row) throws SQLException {
        return new Incident(
                row.getString("id"),
                row.getString("person_id"),
                row.getString("organization_id"),
                row.getDate("date").toLocalDate(),
                IncidentType.valueOf(row.getString("type")),
                row.getString("description"),
                row.getString("registered_by"),
                row.getTimestamp("registered_at").toInstant());
    }
}
