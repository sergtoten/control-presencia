package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.Deserializer;

import java.util.List;
import java.util.Optional;

public final class AssignmentsReader {

    static final String ASSIGNMENTS = "assignments";
    static final int MAX_ENTRIES = 500;

    public static Optional<List<Assignment>> from(UseCase.Input input, String organizationId, String scheduleId,
                                                   Deserializer<List<AssignmentEntry>> deserializer) {
        AssignmentEntryParser parser = new AssignmentEntryParser(organizationId, scheduleId);
        return entries(input, deserializer).flatMap(parser::parseAll);
    }

    private static Optional<List<AssignmentEntry>> entries(UseCase.Input input,
                                                           Deserializer<List<AssignmentEntry>> deserializer) {
        String raw = input.get(ASSIGNMENTS);
        if (raw == null) return Optional.empty();
        try {
            return Optional.ofNullable(deserializer.deserialize(raw))
                    .filter(list -> !list.isEmpty() && list.size() <= MAX_ENTRIES);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
