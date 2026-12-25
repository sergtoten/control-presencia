package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.time.LocalDate;

public record EditEntry(
        String eventId, Instant occurredAt, String personId,
        String organizationId, String affectedPersonId, LocalDate date
) {
}
