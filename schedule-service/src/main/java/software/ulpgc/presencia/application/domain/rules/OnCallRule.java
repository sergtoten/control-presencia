package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class OnCallRule implements ScheduleRule {
    @Override
    public void validateSlots(List<TimeSlot> slots, Set<DayOfWeek> days) {
        if (slots.size() != 1 || !slots.getFirst().duration().equals(Duration.ofHours(24)) || !days.isEmpty()) throw new InvalidSlots();
    }

    @Override
    public void validateAssignment(Assignment assignment, Schedule schedule) {
        if (!(assignment instanceof DayAssignment)) throw new AssignmentTypeMismatch();
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, Schedule schedule, Assignment assignment) {
        if (!(assignment instanceof DayAssignment day) || !day.covers(date)) return List.of();
        return schedule.slots();
    }
}
