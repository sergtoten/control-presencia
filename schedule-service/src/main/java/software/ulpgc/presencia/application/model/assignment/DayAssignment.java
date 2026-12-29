package software.ulpgc.presencia.application.model.assignment;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public record DayAssignment(String assignmentId, String organizationId, String personId, String scheduleId, LocalDate date, String shiftName) implements Assignment {

    public static DayAssignment create(String organizationId, String personId, String scheduleId, LocalDate date, String shiftName) {
        return new DayAssignment(UUID.randomUUID().toString(), organizationId, personId, scheduleId, date, shiftName);
    }

    @Override
    public boolean covers(LocalDate date) {
        return this.date.equals(date);
    }

    @Override
    public LocalDate from() {
        return date;
    }

    @Override
    public LocalDate to() {
        return date;
    }

    @Override
    public Optional<String> shift() {
        return Optional.ofNullable(shiftName);
    }
}
