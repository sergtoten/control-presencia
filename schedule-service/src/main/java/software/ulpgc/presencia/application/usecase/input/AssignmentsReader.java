package software.ulpgc.presencia.application.usecase.input;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class AssignmentsReader {

    static final String ASSIGNMENTS = "assignments";
    static final int MAX_ENTRIES = 500;
    static final int MAX_SHIFT_LENGTH = 50;
    private static final Gson GSON = new Gson();

    private record Entry(String personId, String from, String to, String date, String shift) {}

    public static Optional<List<Assignment>> from(UseCase.Input input, String organizationId, String scheduleId) {
        String raw = input.get(ASSIGNMENTS);
        if (raw == null) return Optional.empty();
        try {
            Entry[] entries = GSON.fromJson(raw, Entry[].class);
            return entries == null || entries.length == 0 || entries.length > MAX_ENTRIES
                    ? Optional.empty()
                    : toAssignments(entries, organizationId, scheduleId);
        } catch (JsonParseException e) {
            return Optional.empty();
        }
    }

    private static Optional<List<Assignment>> toAssignments(Entry[] entries, String organizationId, String scheduleId) {
        List<Assignment> assignments = Arrays.stream(entries)
                .map(entry -> toAssignment(entry, organizationId, scheduleId))
                .flatMap(Optional::stream)
                .toList();
        return assignments.size() == entries.length ? Optional.of(assignments) : Optional.empty();
    }

    private static Optional<Assignment> toAssignment(Entry entry, String organizationId, String scheduleId) {
        if (entry == null) return Optional.empty();
        Optional<String> personId = UuidReader.parse(entry.personId());
        if (personId.isEmpty()) return Optional.empty();
        return entry.date() != null
                ? day(entry, organizationId, personId.get(), scheduleId)
                : period(entry, organizationId, personId.get(), scheduleId);
    }

    private static Optional<Assignment> day(Entry entry, String organizationId, String personId, String scheduleId) {
        Optional<LocalDate> date = DateReader.parse(entry.date());
        if (date.isEmpty() || entry.from() != null || entry.to() != null || !validShift(entry.shift())) return Optional.empty();
        String shift = entry.shift() == null ? null : entry.shift().trim();
        return Optional.of(DayAssignment.create(organizationId, personId, scheduleId, date.get(), shift));
    }

    private static Optional<Assignment> period(Entry entry, String organizationId, String personId, String scheduleId) {
        Optional<LocalDate> from = DateReader.parse(entry.from());
        Optional<LocalDate> to = DateReader.parse(entry.to());
        if (from.isEmpty() || to.isEmpty() || entry.shift() != null || from.get().isAfter(to.get())) return Optional.empty();
        return Optional.of(PeriodAssignment.create(organizationId, personId, scheduleId, from.get(), to.get()));
    }

    private static boolean validShift(String shift) {
        return shift == null || (!shift.isBlank() && shift.trim().length() <= MAX_SHIFT_LENGTH);
    }
}
