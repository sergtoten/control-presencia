package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AlreadyClockedIn;
import software.ulpgc.presencia.application.domain.exception.NotClockedIn;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;

import java.util.Optional;

public class ClockRules {

    private ClockRules() {}
    public static void validatePunch(Optional<Punch> last, ClockType requested) {
        boolean isIn = last.map(punch -> punch.type() == ClockType.IN).orElse(false);
        if (isIn && requested == ClockType.IN) throw new AlreadyClockedIn();
        if (!isIn && requested == ClockType.OUT) throw new NotClockedIn();
    }
}
