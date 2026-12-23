package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.ClockCode;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.model.event.ClockCodeGenerated;
import software.ulpgc.presencia.application.model.event.ClockEvent;
import software.ulpgc.presencia.application.model.event.ClockRecorded;
import software.ulpgc.presencia.application.model.event.ClockRejected;

import java.time.Instant;
import java.util.UUID;

public final class ClockEvents {

    private ClockEvents() {
    }

    public static ClockEvent recorded(Punch punch) {
        return new ClockRecorded(newId(), punch.occurredAt(), punch.personId(), punch.organizationId(),
                punch.punchId(), punch.type(), punch.origin());
    }

    public static ClockEvent rejected(Instant now, String callerId, String organizationId, ClockType type, String reason) {
        return new ClockRejected(newId(), now, callerId, organizationId, type, reason);
    }

    public static ClockEvent codeGenerated(Instant now, String callerId, ClockCode code) {
        return new ClockCodeGenerated(newId(), now, callerId, code.organizationId(), code.expiresAt());
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }
}
