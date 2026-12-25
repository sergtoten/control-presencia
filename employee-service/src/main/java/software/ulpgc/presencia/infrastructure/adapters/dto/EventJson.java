package software.ulpgc.presencia.infrastructure.adapters.dto;

public record EventJson(
        String eventId,
        String occurredAt,
        String source,
        String type,
        String personId,
        String organizationId,
        String affectedPersonId
) {
}
