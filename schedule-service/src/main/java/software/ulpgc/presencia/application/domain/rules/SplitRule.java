package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class SplitRule implements ScheduleRule {
    @Override
    public void validateSlots(List<TimeSlot> slots, Set<DayOfWeek> days) {
        if (slots.size() < 2 || days.isEmpty()) throw new InvalidSlots();
        if (slots.stream().anyMatch(TimeSlot::endsNextDay)) throw new InvalidSlots();
        if (hasOverlap(slots)) throw new InvalidSlots();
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

    private boolean hasOverlap(List<TimeSlot> slots) {
        List<TimeSlot> sorted = slots.stream().sorted(Comparator.comparing(TimeSlot::start)).toList();
        for (int i = 1; i < sorted.size(); i++)
            if (sorted.get(i).start().isBefore(sorted.get(i - 1).end())) return true;
        return false;
    }
}
