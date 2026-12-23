package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;
import software.ulpgc.presencia.application.ports.Deserializer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class AssignmentsReader {

    static final String ASSIGNMENTS = "assignments";
    static final int MAX_ENTRIES = 500;
    static final int MAX_SHIFT_LENGTH = 50;
    public static Optional<List<Assignment>> from(UseCase.Input input, String organizationId, String scheduleId,
                                                   Deserializer<List<AssignmentEntry>> deserializer) {
        String raw = input.get(ASSIGNMENTS);
        if (raw == null) return Optional.empty();
        try {
            List<AssignmentEntry> entries = deserializer.deserialize(raw);
            return entries == null || entries.isEmpty() || entries.size() > MAX_ENTRIES
                    ? Optional.empty()
                    : toAssignments(entries, organizationId, scheduleId);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private static Optional<List<Assignment>> toAssignments(List<AssignmentEntry> entries, String organizationId, String scheduleId) {
        List<Assignment> assignments = entries.stream()
                .map(entry -> toAssignment(entry, organizationId, scheduleId))
                .flatMap(Optional::stream)
                .toList();
        return assignments.size() == entries.size() ? Optional.of(assignments) : Optional.empty();
    }

    private static Optional<Assignment> toAssignment(AssignmentEntry entry, String organizationId, String scheduleId) {
        if (entry == null) return Optional.empty();
        Optional<String> personId = UuidReader.parse(entry.personId());
        if (personId.isEmpty()) return Optional.empty();
        return entry.date() != null
                ? day(entry, organizationId, personId.get(), scheduleId)
                : period(entry, organizationId, personId.get(), scheduleId);
    }

    private static Optional<Assignment> day(AssignmentEntry entry, String organizationId, String personId, String scheduleId) {
        Optional<LocalDate> date = DateReader.parse(entry.date());
        if (date.isEmpty() || entry.from() != null || entry.to() != null || !validShift(entry.shift())) return Optional.empty();
        String shift = entry.shift() == null ? null : entry.shift().trim();
        return Optional.of(DayAssignment.create(organizationId, personId, scheduleId, date.get(), shift));
    }

    private static Optional<Assignment> period(AssignmentEntry entry, String organizationId, String personId, String scheduleId) {
        Optional<LocalDate> from = DateReader.parse(entry.from());
        Optional<LocalDate> to = DateReader.parse(entry.to());
        if (from.isEmpty() || to.isEmpty() || entry.shift() != null || from.get().isAfter(to.get())) return Optional.empty();
        return Optional.of(PeriodAssignment.create(organizationId, personId, scheduleId, from.get(), to.get()));
    }

    private static boolean validShift(String shift) {
        return shift == null || (!shift.isBlank() && shift.trim().length() <= MAX_SHIFT_LENGTH);
    }
}
