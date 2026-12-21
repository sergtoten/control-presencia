package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public record ExceptionRemoved(
        String eventId,
        Instant occurredAt,
        String personId,
        String organizationId,
        String exceptionId,
        Optional<String> assigneeId,
        LocalDate date
) implements ScheduleEvent {}
