package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.exception.ScheduleNotFound;
import software.ulpgc.presencia.application.domain.rules.AssignmentRules;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.domain.rules.ScheduleRule;
import software.ulpgc.presencia.application.domain.rules.ScheduleRules;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentBatchChecks {

    private final MembershipDirectory directory;
    private final ScheduleStore schedules;
    private final ScheduleAssignmentStore assignments;

    public AssignmentBatchChecks(MembershipDirectory directory, ScheduleStore schedules, ScheduleAssignmentStore assignments) {
        this.directory = directory;
        this.schedules = schedules;
        this.assignments = assignments;
    }

    public void validate(String organizationId, String scheduleId, List<Assignment> requested) {
        validateTypes(findSchedule(organizationId, scheduleId), requested);
        validateAssignees(organizationId, requested);
        validateNoOverlaps(organizationId, requested);
    }

    private Schedule findSchedule(String organizationId, String scheduleId) {
        return schedules.findBy(scheduleId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(ScheduleNotFound::new);
    }

    private void validateTypes(Schedule schedule, List<Assignment> requested) {
        ScheduleRule rule = ScheduleRules.of(schedule.type());
        requested.forEach(assignment -> rule.validateAssignment(assignment, schedule));
    }

    private void validateAssignees(String organizationId, List<Assignment> requested) {
        requested.stream().map(Assignment::personId).distinct()
                .forEach(personId -> ScheduleAccessRules.validateAssignee(directory.roleOf(personId, organizationId)));
    }

    private void validateNoOverlaps(String organizationId, List<Assignment> requested) {
        Map<String, List<Assignment>> known = new HashMap<>();
        for (Assignment assignment : requested) {
            List<Assignment> others = known.computeIfAbsent(assignment.personId(),
                    personId -> new ArrayList<>(assignments.assignmentsOf(organizationId, personId)));
            AssignmentRules.validateNoOverlap(assignment, others);
            others.add(assignment);
        }
    }
}
