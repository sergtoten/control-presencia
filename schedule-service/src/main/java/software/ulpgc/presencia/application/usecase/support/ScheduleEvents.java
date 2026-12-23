package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.rules.AssignmentRules;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.event.AssignmentRemoved;
import software.ulpgc.presencia.application.model.event.ExceptionAdded;
import software.ulpgc.presencia.application.model.event.ExceptionRemoved;
import software.ulpgc.presencia.application.model.event.ScheduleAssigned;
import software.ulpgc.presencia.application.model.event.ScheduleDefined;
import software.ulpgc.presencia.application.model.event.ScheduleEvent;

import java.time.Instant;
import java.util.UUID;

public final class ScheduleEvents {

    private ScheduleEvents() {
    }

    public static ScheduleEvent defined(Instant now, String callerId, Schedule schedule) {
        return new ScheduleDefined(newId(), now, callerId,
                schedule.organizationId(), schedule.scheduleId(), schedule.type());
    }

    public static ScheduleEvent assigned(Instant now, String callerId, Assignment assignment) {
        AssignmentRules.Range range = AssignmentRules.rangeOf(assignment);
        return new ScheduleAssigned(newId(), now, callerId, assignment.organizationId(),
                assignment.assignmentId(), assignment.personId(), assignment.scheduleId(),
                range.from(), range.to(), AssignmentRules.shiftOf(assignment));
    }

    public static ScheduleEvent exceptionAdded(Instant now, String callerId, ScheduleException exception) {
        return new ExceptionAdded(newId(), now, callerId, exception.organizationId(),
                exception.exceptionId(), exception.personId(), exception.date());
    }

    public static ScheduleEvent assignmentRemoved(Instant now, String callerId, Assignment assignment) {
        return new AssignmentRemoved(newId(), now, callerId,
                assignment.organizationId(), assignment.assignmentId(), assignment.personId());
    }

    public static ScheduleEvent exceptionRemoved(Instant now, String callerId, ScheduleException exception) {
        return new ExceptionRemoved(newId(), now, callerId, exception.organizationId(),
                exception.exceptionId(), exception.personId(), exception.date());
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }
}
