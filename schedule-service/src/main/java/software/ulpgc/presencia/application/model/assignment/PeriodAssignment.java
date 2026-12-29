package software.ulpgc.presencia.application.model.assignment;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public record PeriodAssignment(String assignmentId, String organizationId, String personId, String scheduleId, LocalDate from, LocalDate to) implements Assignment {

    public static PeriodAssignment create(String organizationId, String personId, String scheduleId, LocalDate from, LocalDate to) {
        return new PeriodAssignment(UUID.randomUUID().toString(), organizationId, personId, scheduleId, from, to);
    }

    @Override
    public boolean covers(LocalDate date) {
        return !date.isBefore(from()) && !date.isAfter(to());
    }

    @Override
    public Optional<String> shift() {
        return Optional.empty();
    }
}
