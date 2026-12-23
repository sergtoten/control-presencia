package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Punch;

public record PunchView(String punchId, String personId, String type, String origin, String occurredAt) {

    public static PunchView of(Punch punch) {
        return new PunchView(punch.punchId(), punch.personId(), punch.type().name(),
                punch.origin().name(), punch.occurredAt().toString());
    }
}
