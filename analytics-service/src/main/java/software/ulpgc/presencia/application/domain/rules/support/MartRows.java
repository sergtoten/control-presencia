package software.ulpgc.presencia.application.domain.rules.support;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.model.event.ClockPunched;
import software.ulpgc.presencia.application.model.event.ClockRefused;
import software.ulpgc.presencia.application.model.event.IncidentRecorded;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public final class MartRows {

    private MartRows() {
    }

    public static MartChanges punch(String organizationId, ClockPunched punch, LocalDate day, List<ActivityCount> activity) {
        int entry = count(punch.entry());
        int qr = count(punch.qr());
        return attendance(new AttendanceDay(organizationId, punch.personId(), day,
                entry, 1 - entry, qr, 1 - qr, 0), activity);
    }

    public static MartChanges rejection(String organizationId, ClockRefused refused, LocalDate day, List<ActivityCount> activity) {
        return attendance(new AttendanceDay(organizationId, refused.personId(), day, 0, 0, 0, 0, 1), activity);
    }

    public static MartChanges incident(String organizationId, IncidentRecorded incident, List<ActivityCount> activity) {
        return new MartChanges(List.of(), activity, List.of(new IncidentCount(organizationId, incident.personId(),
                YearMonth.from(incident.date()), incident.incidentType(), 1)));
    }

    public static MartChanges activityOnly(List<ActivityCount> activity) {
        return new MartChanges(List.of(), activity, List.of());
    }

    private static MartChanges attendance(AttendanceDay attendance, List<ActivityCount> activity) {
        return new MartChanges(List.of(attendance), activity, List.of());
    }

    private static int count(boolean condition) {
        return condition ? 1 : 0;
    }
}
