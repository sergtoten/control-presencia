package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public final class ExpectedSlotsRules {

    private ExpectedSlotsRules() {
    }

    public static List<TimeSlot> resolve(String personId, LocalDate date, List<ScheduleException> exceptionsOnDate,
                                         List<Assignment> assignmentsOfPerson, Function<Assignment, List<TimeSlot>> scheduled) {
        return exceptionOf(exceptionsOnDate, Optional.of(personId))
                .map(ScheduleException::slots)
                .orElseGet(() -> resolveAssigned(date, exceptionsOnDate, assignmentsOfPerson, scheduled));
    }

    private static List<TimeSlot> resolveAssigned(LocalDate date, List<ScheduleException> exceptionsOnDate,
                                                  List<Assignment> assignmentsOfPerson, Function<Assignment, List<TimeSlot>> scheduled) {
        return assignmentsOfPerson.stream().filter(candidate -> candidate.covers(date)).findFirst()
                .map(assignment -> resolveScheduled(assignment, exceptionsOnDate, scheduled))
                .orElse(List.of());
    }

    private static List<TimeSlot> resolveScheduled(Assignment assignment, List<ScheduleException> exceptionsOnDate,
                                                   Function<Assignment, List<TimeSlot>> scheduled) {
        return exceptionOf(exceptionsOnDate, Optional.empty()).map(ScheduleException::slots)
                .orElseGet(() -> scheduled.apply(assignment));
    }

    private static Optional<ScheduleException> exceptionOf(List<ScheduleException> exceptions, Optional<String> owner) {
        return exceptions.stream().filter(exception -> exception.personId().equals(owner)).findFirst();
    }
}
