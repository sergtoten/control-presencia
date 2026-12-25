package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;

import java.util.List;

public record AnalyticsView(List<Attendance> attendance, List<Activity> activity, List<Incidents> incidents) {

    public record Attendance(String personId, String day, int entries, int exits,
                             int qrPunches, int codePunches, int rejected) {
    }

    public record Activity(String day, String eventType, int total) {
    }

    public record Incidents(String personId, String month, String type, int total) {
    }

    public static AnalyticsView of(List<AttendanceDay> attendance, List<ActivityCount> activity,
                                   List<IncidentCount> incidents) {
        return new AnalyticsView(
                attendance.stream().map(row -> new Attendance(row.personId(), row.day().toString(), row.entries(),
                        row.exits(), row.qrPunches(), row.codePunches(), row.rejected())).toList(),
                activity.stream().map(row -> new Activity(row.day().toString(), row.eventType(), row.total())).toList(),
                incidents.stream().map(row -> new Incidents(row.personId(), row.month().toString(), row.type(),
                        row.total())).toList());
    }
}
