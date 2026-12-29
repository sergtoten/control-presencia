package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

record AssignmentEntryParser(String organizationId, String scheduleId) {

    static final int MAX_SHIFT_LENGTH = 50;

    Optional<List<Assignment>> parseAll(List<AssignmentEntry> entries) {
        List<Assignment> assignments = entries.stream().map(this::parse).flatMap(Optional::stream).toList();
        return Optional.of(assignments).filter(parsed -> parsed.size() == entries.size());
    }

    private Optional<Assignment> parse(AssignmentEntry entry) {
        if (entry == null) return Optional.empty();
        return UuidReader.parse(entry.personId()).flatMap(personId -> entry.date() != null
                ? day(entry, personId)
                : period(entry, personId));
    }

    private Optional<Assignment> day(AssignmentEntry entry, String personId) {
        Optional<LocalDate> date = DateReader.parse(entry.date());
        if (date.isEmpty() || entry.from() != null || entry.to() != null || !validShift(entry.shift())) return Optional.empty();
        String shift = entry.shift() == null ? null : entry.shift().trim();
        return Optional.of(DayAssignment.create(organizationId, personId, scheduleId, date.get(), shift));
    }

    private Optional<Assignment> period(AssignmentEntry entry, String personId) {
        Optional<LocalDate> from = DateReader.parse(entry.from());
        Optional<LocalDate> to = DateReader.parse(entry.to());
        if (from.isEmpty() || to.isEmpty() || entry.shift() != null || from.get().isAfter(to.get())) return Optional.empty();
        return Optional.of(PeriodAssignment.create(organizationId, personId, scheduleId, from.get(), to.get()));
    }

    private boolean validShift(String shift) {
        return shift == null || (!shift.isBlank() && shift.trim().length() <= MAX_SHIFT_LENGTH);
    }
}
