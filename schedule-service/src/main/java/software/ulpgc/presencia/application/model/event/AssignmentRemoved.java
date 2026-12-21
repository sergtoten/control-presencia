package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record AssignmentRemoved(
        String eventId,
        Instant occurredAt,
        String personId,
        String organizationId,
        String assignmentId,
        String assigneeId
) implements ScheduleEvent {}
