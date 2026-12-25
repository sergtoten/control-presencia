package software.ulpgc.presencia.application.model;

import java.time.YearMonth;

public record IncidentCount(String organizationId, String personId, YearMonth month, String type, int total) {
}
