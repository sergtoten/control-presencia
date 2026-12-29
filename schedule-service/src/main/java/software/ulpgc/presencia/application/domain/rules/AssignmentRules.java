package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssignmentOverlap;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class AssignmentRules {

    public record Range(LocalDate from, LocalDate to) {}

    private AssignmentRules() {
    }

    public static Range rangeOf(Assignment assignment) {
        return switch (assignment) {
            case PeriodAssignment period -> new Range(period.from(), period.to());
            case DayAssignment day -> new Range(day.date(), day.date());
        };
    }

    public static Optional<String> shiftOf(Assignment assignment) {
        return assignment instanceof DayAssignment day ? Optional.ofNullable(day.shiftName()) : Optional.empty();
    }

    public static void validateNoOverlap(Assignment candidate, List<Assignment> others) {
        Range range = rangeOf(candidate);
        if (others.stream().anyMatch(
                other -> other.overlaps(range.from(), range.to()))) throw new AssignmentOverlap();
    }
}
