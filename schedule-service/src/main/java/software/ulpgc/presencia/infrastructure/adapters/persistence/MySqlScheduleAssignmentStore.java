package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.AssignmentRows;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.Sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlScheduleAssignmentStore implements ScheduleAssignmentStore {

    private static final String INSERT_ASSIGNMENT =
            "INSERT INTO schedule_assignments (id, organization_id, person_id, schedule_id, kind, from_date, to_date, shift_name, created_by, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
    private static final String FIND_ASSIGNMENT = "SELECT " + AssignmentRows.COLUMNS + " FROM schedule_assignments WHERE id = ?";
    private static final String FIND_BY_PERSON =
            "SELECT " + AssignmentRows.COLUMNS + " FROM schedule_assignments WHERE organization_id = ? AND person_id = ? ORDER BY from_date";
    private static final String DELETE_ASSIGNMENT = "DELETE FROM schedule_assignments WHERE id = ?";

    private final Connection connection;
    private final PreparedStatement insert;
    private final PreparedStatement find;
    private final PreparedStatement byPerson;
    private final PreparedStatement delete;

    private MySqlScheduleAssignmentStore(Connection connection) throws SQLException {
        this.connection = connection;
        this.insert = connection.prepareStatement(INSERT_ASSIGNMENT);
        this.find = connection.prepareStatement(FIND_ASSIGNMENT);
        this.byPerson = connection.prepareStatement(FIND_BY_PERSON);
        this.delete = connection.prepareStatement(DELETE_ASSIGNMENT);
    }

    public static MySqlScheduleAssignmentStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlScheduleAssignmentStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized void saveAll(List<Assignment> assignments, String createdBy) {
        try {
            connection.setAutoCommit(false);
            for (Assignment assignment : assignments) insertAssignment(assignment, createdBy);
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        } finally {
            restoreAutoCommit();
        }
    }

    @Override
    public synchronized Optional<Assignment> findBy(String assignmentId) {
        return Sql.query(() -> {
            find.setString(1, assignmentId);
            try (ResultSet resultSet = find.executeQuery()) {
                return resultSet.next() ? Optional.of(AssignmentRows.toAssignment(resultSet)) : Optional.empty();
            }
        });
    }

    @Override
    public synchronized List<Assignment> assignmentsOf(String organizationId, String personId) {
        return Sql.query(() -> {
            byPerson.setString(1, organizationId);
            byPerson.setString(2, personId);
            try (ResultSet resultSet = byPerson.executeQuery()) {
                return toList(resultSet);
            }
        });
    }

    @Override
    public synchronized void delete(String assignmentId) {
        Sql.execute(() -> {
            delete.setString(1, assignmentId);
            delete.executeUpdate();
        });
    }

    private void insertAssignment(Assignment assignment, String createdBy) throws SQLException {
        AssignmentRows.bind(insert, assignment);
        insert.setString(9, createdBy);
        insert.executeUpdate();
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void restoreAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }

    private List<Assignment> toList(ResultSet resultSet) throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        while (resultSet.next()) assignments.add(AssignmentRows.toAssignment(resultSet));
        return assignments;
    }
}
