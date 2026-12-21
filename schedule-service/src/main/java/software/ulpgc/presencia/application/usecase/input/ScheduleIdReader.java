package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class ScheduleIdReader {

    static final String SCHEDULE_ID = "scheduleId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, SCHEDULE_ID);
    }
}
