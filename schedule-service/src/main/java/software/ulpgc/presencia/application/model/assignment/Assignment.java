package software.ulpgc.presencia.application.model.assignment;

import java.time.LocalDate;
import java.util.Optional;

public sealed interface Assignment permits PeriodAssignment, DayAssignment {

    String assignmentId();
    String organizationId();
    String personId();
    String scheduleId();
    LocalDate from();
    LocalDate to();
    Optional<String> shift();
    boolean covers(LocalDate date);

    default boolean overlaps(LocalDate otherFrom, LocalDate otherTo) {
        return !from().isAfter(otherTo) && !to().isBefore(otherFrom);
    }

}
