package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.AssignmentRemoved;
import software.ulpgc.presencia.application.model.event.ExceptionAdded;
import software.ulpgc.presencia.application.model.event.ExceptionRemoved;
import software.ulpgc.presencia.application.model.event.ScheduleAssigned;
import software.ulpgc.presencia.application.model.event.ScheduleDefined;
import software.ulpgc.presencia.application.model.event.ScheduleEvent;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class EventJsonMapper {

    private static final String SOURCE = "schedule-service";

    private EventJsonMapper() {
    }

    public static EventJson from(ScheduleEvent event) {
        return switch (event) {
            case ScheduleDefined e -> json(e, "ScheduleDefined", defined(e));
            case ScheduleAssigned e -> json(e, "ScheduleAssigned", assigned(e));
            case ExceptionAdded e -> json(e, "ExceptionAdded",
                    exception(e.exceptionId(), e.date(), e.assigneeId()));
            case AssignmentRemoved e -> json(e, "AssignmentRemoved", Map.of("assignmentId", e.assignmentId(), "assigneeId", e.assigneeId()));
            case ExceptionRemoved e -> json(e, "ExceptionRemoved",
                    exception(e.exceptionId(), e.date(), e.assigneeId()));
        };
    }

    private static EventJson json(ScheduleEvent event, String type, Map<String, String> data) {
        return new EventJson(event.eventId(), event.occurredAt().toString(), SOURCE, type,
                event.personId(), event.organizationId(), data);
    }

    private static Map<String, String> defined(ScheduleDefined event) {
        return Map.of("scheduleId", event.scheduleId(), "scheduleType", event.type().name());
    }

    private static Map<String, String> assigned(ScheduleAssigned event) {
        Map<String, String> data = new HashMap<>(Map.of(
                "assignmentId", event.assignmentId(),
                "assigneeId", event.assigneeId(),
                "scheduleId", event.scheduleId(),
                "from", event.from().toString(),
                "to", event.to().toString()));
        event.shiftName().ifPresent(shift -> data.put("shiftName", shift));
        return data;
    }

    private static Map<String, String> exception(String exceptionId, LocalDate date, Optional<String> assigneeId) {
        Map<String, String> data = new HashMap<>(Map.of("exceptionId", exceptionId, "date", date.toString()));
        assigneeId.ifPresent(assignee -> data.put("assigneeId", assignee));
        return data;
    }
}
