package software.ulpgc.presencia.application.model;

import java.util.List;
public record MartChanges(List<AttendanceDay> attendance, List<ActivityCount> activity, List<IncidentCount> incidents) {

    public static MartChanges none() {
        return new MartChanges(List.of(), List.of(), List.of());
    }
}
