package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

final class RuleFixtures {

    static final String ORGANIZATION = "org-1";
    static final String PERSON = "person-1";
    static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);
    static final LocalDate SUNDAY = LocalDate.of(2026, 12, 27);
    static final Set<DayOfWeek> WEEKDAYS = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    private RuleFixtures() {
    }

    static TimeSlot slot(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end), Optional.empty());
    }

    static TimeSlot slot(String name, String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end), Optional.of(name));
    }

    static Schedule schedule(ScheduleType type, List<TimeSlot> slots, Set<DayOfWeek> days) {
        return Schedule.create("schedule", ORGANIZATION, type, slots, days);
    }

    static PeriodAssignment period(Schedule schedule) {
        return PeriodAssignment.create(ORGANIZATION, PERSON, schedule.scheduleId(), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
    }

    static DayAssignment day(Schedule schedule, LocalDate date, String shiftName) {
        return DayAssignment.create(ORGANIZATION, PERSON, schedule.scheduleId(), date, shiftName);
    }
}
