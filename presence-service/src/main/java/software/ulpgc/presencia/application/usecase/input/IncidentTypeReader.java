package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.IncidentType;

import java.util.Optional;

public final class IncidentTypeReader {

    static final String TYPE = "type";

    public static Optional<IncidentType> from(UseCase.Input input) {
        String raw = input.get(TYPE);
        if (raw == null) return Optional.empty();
        try {
            return Optional.of(IncidentType.valueOf(raw.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
