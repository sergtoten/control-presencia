package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record EmployeeSaved(String eventId, Instant occurredAt, String personId,
                            String organizationId, String affectedPersonId) {
}
