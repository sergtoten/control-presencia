package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class AssigneeIdReader {

    static final String ASSIGNEE_ID = "assigneeId";
    public static Optional<Optional<String>> optionalFrom(UseCase.Input input) {
        String raw = input.get(ASSIGNEE_ID);
        if (raw == null || raw.isBlank()) return Optional.of(Optional.empty());
        return UuidReader.from(input, ASSIGNEE_ID).map(Optional::of);
    }
}
