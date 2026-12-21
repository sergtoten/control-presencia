package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.event.ScheduleEvent;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class Doubles {

    public static final String ORG = "00000000-0000-0000-0000-0000000000a0";
    public static final String ADMIN = "00000000-0000-0000-0000-0000000000a1";
    public static final String MANAGER = "00000000-0000-0000-0000-0000000000b1";
    public static final String EMPLOYEE = "00000000-0000-0000-0000-0000000000e1";
    public static final String EMPLOYEE_2 = "00000000-0000-0000-0000-0000000000e2";
    public static final String STRANGER = "00000000-0000-0000-0000-0000000000f1";
    public static final Clock CLOCK = () -> Instant.parse("2027-01-05T10:00:00Z");
    public static final Set<DayOfWeek> WEEKDAYS = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    private Doubles() {
    }

    public static MembershipDirectory directory() {
        Map<String, String> roles = Map.of(ADMIN, "ADMIN", MANAGER, "MANAGER", EMPLOYEE, "EMPLOYEE", EMPLOYEE_2, "EMPLOYEE");
        return (personId, organizationId) -> Optional.ofNullable(roles.get(personId));
    }

    public static String body(UseCase.Output output) {
        return new String(output.result(), StandardCharsets.UTF_8);
    }

    public static TimeSlot slot(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end), Optional.empty());
    }

    public static TimeSlot slot(String name, String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end), Optional.of(name));
    }

    public static Schedule office() {
        return Schedule.create("Oficina", ORG, ScheduleType.CONTINUOUS, List.of(slot("08:00", "15:00")), WEEKDAYS);
    }

    public static Schedule hospital() {
        return Schedule.create("Hospital", ORG, ScheduleType.SHIFTS,
                List.of(slot("manana", "07:00", "15:00"), slot("noche", "22:00", "06:00")), Set.of());
    }

    public static class InMemorySchedules implements ScheduleStore {
        private final Map<String, Schedule> schedules = new HashMap<>();

        public List<Schedule> all() {
            return new ArrayList<>(schedules.values());
        }

        @Override
        public boolean save(Schedule schedule, String createdBy) {
            boolean exists = schedules.values().stream()
                    .anyMatch(other -> other.organizationId().equals(schedule.organizationId()) && other.name().equals(schedule.name()));
            if (exists) return false;
            schedules.put(schedule.scheduleId(), schedule);
            return true;
        }

        @Override
        public Optional<Schedule> findBy(String scheduleId) {
            return Optional.ofNullable(schedules.get(scheduleId));
        }

        @Override
        public List<Schedule> schedulesOf(String organizationId) {
            return schedules.values().stream().filter(schedule -> schedule.organizationId().equals(organizationId)).toList();
        }
    }

    public static class InMemoryAssignments implements ScheduleAssignmentStore {
        private final List<Assignment> assignments = new ArrayList<>();

        public List<Assignment> all() {
            return List.copyOf(assignments);
        }

        @Override
        public void saveAll(List<Assignment> toSave, String createdBy) {
            assignments.addAll(toSave);
        }

        @Override
        public Optional<Assignment> findBy(String assignmentId) {
            return assignments.stream().filter(assignment -> assignment.assignmentId().equals(assignmentId)).findFirst();
        }

        @Override
        public List<Assignment> assignmentsOf(String organizationId, String personId) {
            return assignments.stream()
                    .filter(assignment -> assignment.organizationId().equals(organizationId) && assignment.personId().equals(personId))
                    .toList();
        }

        @Override
        public void delete(String assignmentId) {
            assignments.removeIf(assignment -> assignment.assignmentId().equals(assignmentId));
        }
    }

    public static class InMemoryExceptions implements ScheduleExceptionStore {
        private final List<ScheduleException> exceptions = new ArrayList<>();

        public List<ScheduleException> all() {
            return List.copyOf(exceptions);
        }

        @Override
        public void save(ScheduleException exception, String createdBy) {
            exceptions.add(exception);
        }

        @Override
        public Optional<ScheduleException> findBy(String exceptionId) {
            return exceptions.stream().filter(exception -> exception.exceptionId().equals(exceptionId)).findFirst();
        }

        @Override
        public List<ScheduleException> exceptionsOn(String organizationId, LocalDate date) {
            return exceptions.stream()
                    .filter(exception -> exception.organizationId().equals(organizationId) && exception.date().equals(date))
                    .toList();
        }

        @Override
        public void delete(String exceptionId) {
            exceptions.removeIf(exception -> exception.exceptionId().equals(exceptionId));
        }
    }

    public static class Events implements EventPublisher {
        private final List<ScheduleEvent> published = new ArrayList<>();

        public List<ScheduleEvent> published() {
            return List.copyOf(published);
        }

        @Override
        public void publish(ScheduleEvent event) {
            published.add(event);
        }
    }
}
