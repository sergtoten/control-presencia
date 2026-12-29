package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class ContinuousRule implements ScheduleRule {

    @Override
    public void validateSlots(List<TimeSlot> slots, Set<DayOfWeek> days) {
        if (slots.size() != 1 || days.isEmpty()) throw new InvalidSlots();
        if (slots.getFirst().isFullDay()) throw new InvalidSlots();
    }

    @Override
    public void validateAssignment(Assignment assignment, Schedule schedule) {
        if (!(assignment instanceof PeriodAssignment)) throw new AssignmentTypeMismatch();
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, Schedule schedule, Assignment assignment) {
        if (!assignment.covers(date)) return List.of();
        return schedule.days().contains(date.getDayOfWeek()) ? schedule.slots() : List.of();
    }
}
