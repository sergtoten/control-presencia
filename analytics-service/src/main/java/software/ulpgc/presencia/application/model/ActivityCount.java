package software.ulpgc.presencia.application.model;

import java.time.LocalDate;

public record ActivityCount(String organizationId, LocalDate day, String eventType, int total) {
}
