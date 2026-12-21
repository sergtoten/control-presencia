package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.assignment.Assignment;

import java.util.List;
import java.util.Optional;

public interface ScheduleAssignmentStore {

    void saveAll(List<Assignment> assignments, String createdBy);
    Optional<Assignment> findBy(String assignmentId);
    List<Assignment> assignmentsOf(String organizationId, String personId);
    void delete(String assignmentId);

}
