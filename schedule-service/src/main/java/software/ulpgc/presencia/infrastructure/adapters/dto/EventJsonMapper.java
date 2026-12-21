package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.AssignmentRemoved;
import software.ulpgc.presencia.application.model.event.ExceptionAdded;
import software.ulpgc.presencia.application.model.event.ExceptionRemoved;
import software.ulpgc.presencia.application.model.event.ScheduleAssigned;
import software.ulpgc.presencia.application.model.event.ScheduleDefined;
import software.ulpgc.presencia.application.model.event.ScheduleEvent;

import java.util.LinkedHashMap;
import java.util.Map;

public final class EventJsonMapper {

    private static final String SOURCE = "schedule-service";

    private EventJsonMapper() {
    }

    public static EventJson from(ScheduleEvent event) {
        return switch (event) {
            case ScheduleDefined e -> json(e, "ScheduleDefined", defined(e));
            case ScheduleAssigned e -> json(e, "ScheduleAssigned", assigned(e));
            case ExceptionAdded e -> json(e, "ExceptionAdded", added(e));
            case AssignmentRemoved e -> json(e, "AssignmentRemoved", Map.of("assignmentId", e.assignmentId(), "assigneeId", e.assigneeId()));
            case ExceptionRemoved e -> json(e, "ExceptionRemoved", removed(e));
        };
    }

    private static EventJson json(ScheduleEvent event, String type, Map<String, String> data) {
        return new EventJson(event.eventId(), event.occurredAt().toString(), SOURCE, type,
                event.personId(), event.organizationId(), data);
    }

    private static Map<String, String> defined(ScheduleDefined event) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("scheduleId", event.scheduleId());
        data.put("scheduleType", event.type().name());
        return data;
    }

    private static Map<String, String> assigned(ScheduleAssigned event) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("assignmentId", event.assignmentId());
        data.put("assigneeId", event.assigneeId());
        data.put("scheduleId", event.scheduleId());
        data.put("from", event.from().toString());
        data.put("to", event.to().toString());
        event.shiftName().ifPresent(shift -> data.put("shiftName", shift));
        return data;
    }

    private static Map<String, String> added(ExceptionAdded event) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("exceptionId", event.exceptionId());
        data.put("date", event.date().toString());
        event.assigneeId().ifPresent(assignee -> data.put("assigneeId", assignee));
        return data;
    }

    private static Map<String, String> removed(ExceptionRemoved event) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("exceptionId", event.exceptionId());
        data.put("date", event.date().toString());
        event.assigneeId().ifPresent(assignee -> data.put("assigneeId", assignee));
        return data;
    }
}
