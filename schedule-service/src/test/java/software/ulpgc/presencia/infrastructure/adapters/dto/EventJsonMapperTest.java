package software.ulpgc.presencia.infrastructure.adapters.dto;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.event.AssignmentRemoved;
import software.ulpgc.presencia.application.model.event.ExceptionAdded;
import software.ulpgc.presencia.application.model.event.ExceptionRemoved;
import software.ulpgc.presencia.application.model.event.ScheduleAssigned;
import software.ulpgc.presencia.application.model.event.ScheduleDefined;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class EventJsonMapperTest {

    private static final Instant AT = Instant.parse("2027-01-05T10:00:00Z");

    @Test
    void mapsAScheduleDefinedEvent() {
        EventJson json = EventJsonMapper.from(new ScheduleDefined("e1", AT, "p1", "o1", "s1", ScheduleType.SPLIT));
        assertThat(json.eventId()).isEqualTo("e1");
        assertThat(json.occurredAt()).isEqualTo("2027-01-05T10:00:00Z");
        assertThat(json.source()).isEqualTo("schedule-service");
        assertThat(json.type()).isEqualTo("ScheduleDefined");
        assertThat(json.personId()).isEqualTo("p1");
        assertThat(json.organizationId()).isEqualTo("o1");
        assertThat(json.data()).isEqualTo(Map.of("scheduleId", "s1", "scheduleType", "SPLIT"));
    }

    @Test
    void mapsAScheduleAssignedEventWithShift() {
        EventJson json = EventJsonMapper.from(new ScheduleAssigned("e2", AT, "p1", "o1", "a1", "p2", "s1",
                LocalDate.of(2027, 2, 3), LocalDate.of(2027, 2, 3), Optional.of("noche")));
        assertThat(json.type()).isEqualTo("ScheduleAssigned");
        assertThat(json.data()).containsEntry("assignmentId", "a1").containsEntry("assigneeId", "p2")
                .containsEntry("scheduleId", "s1").containsEntry("from", "2027-02-03")
                .containsEntry("to", "2027-02-03").containsEntry("shiftName", "noche");
    }

    @Test
    void leavesOutTheShiftWhenThereIsNone() {
        EventJson json = EventJsonMapper.from(new ScheduleAssigned("e3", AT, "p1", "o1", "a1", "p2", "s1",
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), Optional.empty()));
        assertThat(json.data()).doesNotContainKey("shiftName");
    }

    @Test
    void mapsAnExceptionForAPerson() {
        EventJson json = EventJsonMapper.from(new ExceptionAdded("e4", AT, "p1", "o1", "x1", Optional.of("p2"), LocalDate.of(2027, 1, 6)));
        assertThat(json.type()).isEqualTo("ExceptionAdded");
        assertThat(json.data()).isEqualTo(Map.of("exceptionId", "x1", "date", "2027-01-06", "assigneeId", "p2"));
    }

    @Test
    void leavesOutTheAssigneeForAnOrganizationWideException() {
        EventJson json = EventJsonMapper.from(new ExceptionAdded("e5", AT, "p1", "o1", "x1", Optional.empty(), LocalDate.of(2027, 1, 6)));
        assertThat(json.data()).doesNotContainKey("assigneeId");
    }

    @Test
    void mapsARemovedAssignment() {
        EventJson json = EventJsonMapper.from(new AssignmentRemoved("e6", AT, "p1", "o1", "a1", "p2"));
        assertThat(json.type()).isEqualTo("AssignmentRemoved");
        assertThat(json.data()).isEqualTo(Map.of("assignmentId", "a1", "assigneeId", "p2"));
    }

    @Test
    void mapsARemovedExceptionForAPerson() {
        EventJson json = EventJsonMapper.from(new ExceptionRemoved("e7", AT, "p1", "o1", "x1", Optional.of("p2"), LocalDate.of(2027, 1, 6)));
        assertThat(json.type()).isEqualTo("ExceptionRemoved");
        assertThat(json.data()).isEqualTo(Map.of("exceptionId", "x1", "date", "2027-01-06", "assigneeId", "p2"));
    }

    @Test
    void leavesOutTheAssigneeOfARemovedOrganizationWideException() {
        EventJson json = EventJsonMapper.from(new ExceptionRemoved("e8", AT, "p1", "o1", "x1", Optional.empty(), LocalDate.of(2027, 1, 6)));
        assertThat(json.data()).doesNotContainKey("assigneeId");
    }
}
