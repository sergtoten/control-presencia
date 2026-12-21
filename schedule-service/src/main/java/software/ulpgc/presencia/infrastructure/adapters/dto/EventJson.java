package software.ulpgc.presencia.infrastructure.adapters.dto;

import java.util.Map;

public record EventJson(
        String eventId,
        String occurredAt,
        String source,
        String type,
        String personId,
        String organizationId,
        Map<String, String> data
) {}
