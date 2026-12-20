package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.domain.exception.ShiftNotInSchedule;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ShiftRule implements ScheduleRule {
    @Override
    public void validateSlots(List<TimeSlot> slots, Set<DayOfWeek> days) {
        if (slots.isEmpty() || !days.isEmpty()) throw new InvalidSlots();
        if (hasUnnamedSlot(slots)) throw new InvalidSlots();
        if (slotNames(slots).size() != slots.size()) throw new InvalidSlots();
    }

    @Override
    public void validateAssignment(Assignment assignment, Schedule schedule) {
        if (!(assignment instanceof DayAssignment day)) throw new AssignmentTypeMismatch();
        if (!slotNames(schedule.slots()).contains(day.shiftName())) throw new ShiftNotInSchedule();
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, Schedule schedule, Assignment assignment) {
        if (!(assignment instanceof DayAssignment day) || !day.covers(date)) return List.of();
        return schedule.slots().stream()
                .filter(slot -> slot.name().equals(Optional.of(day.shiftName())))
                .toList();
    }

    private Set<String> slotNames(List<TimeSlot> slots) {
        return slots.stream().flatMap(slot -> slot.name().stream()).collect(Collectors.toSet());
    }

    private boolean hasUnnamedSlot(List<TimeSlot> slots) {
        return slots.stream().anyMatch(slot -> slot.name().isEmpty());
    }
}
