package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;

import java.util.Optional;

public record StatusView(String personId, boolean present, String since) {

    public static StatusView of(String personId, Optional<Punch> last) {
        Optional<Punch> entry = last.filter(punch -> punch.type() == ClockType.IN);
        return new StatusView(personId, entry.isPresent(),
                entry.map(punch -> punch.occurredAt().toString()).orElse(null));
    }
}
