package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public sealed interface ClockEvent permits ClockRecorded, ClockRejected, ClockCodeGenerated {

    String eventId();
    Instant occurredAt();
    String personId();
    String organizationId();

}
