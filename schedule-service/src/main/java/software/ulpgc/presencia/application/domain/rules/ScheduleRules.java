package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.ScheduleType;

public final class ScheduleRules {

    private ScheduleRules() {
    }

    public static ScheduleRule of(ScheduleType type) {
        return switch (type) {
            case CONTINUOUS -> new ContinuousRule();
            case SPLIT -> new SplitRule();
            case SHIFTS -> new ShiftRule();
            case ON_CALL -> new OnCallRule();
        };
    }
}
