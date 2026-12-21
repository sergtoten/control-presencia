package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.rules.AssignmentRules;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.event.ScheduleAssigned;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.util.List;
import java.util.UUID;

public class AssignmentEvents {

    private final Clock clock;
    private final EventPublisher publisher;

    public AssignmentEvents(Clock clock, EventPublisher publisher) {
        this.clock = clock;
        this.publisher = publisher;
    }

    public void publishAll(String callerId, List<Assignment> assignments) {
        assignments.forEach(assignment -> publisher.publish(assigned(callerId, assignment)));
    }

    private ScheduleAssigned assigned(String callerId, Assignment assignment) {
        AssignmentRules.Range range = AssignmentRules.rangeOf(assignment);
        return new ScheduleAssigned(UUID.randomUUID().toString(), clock.now(), callerId, assignment.organizationId(),
                assignment.assignmentId(), assignment.personId(), assignment.scheduleId(),
                range.from(), range.to(), AssignmentRules.shiftOf(assignment));
    }
}
