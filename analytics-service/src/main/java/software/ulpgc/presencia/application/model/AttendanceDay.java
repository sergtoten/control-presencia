package software.ulpgc.presencia.application.model;

import java.time.LocalDate;

public record AttendanceDay(String organizationId, String personId, LocalDate day,
                            int entries, int exits, int qrPunches, int codePunches, int rejected) {
}
