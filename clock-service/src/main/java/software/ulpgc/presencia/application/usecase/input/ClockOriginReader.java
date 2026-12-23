package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockOrigin;

import java.util.Optional;

public final class ClockOriginReader {

    static final String ORIGIN = "origin";

    public static Optional<ClockOrigin> from(UseCase.Input input) {
        String raw = input.get(ORIGIN);
        if (raw == null) return Optional.empty();
        try {
            return Optional.of(ClockOrigin.valueOf(raw.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
