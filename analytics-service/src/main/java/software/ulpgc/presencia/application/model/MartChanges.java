package software.ulpgc.presencia.application.model;

import java.util.List;

/** What one event adds to the marts: each row is an increment. */
public record MartChanges(List<AttendanceDay> attendance, List<ActivityCount> activity, List<IncidentCount> incidents) {

    public static MartChanges none() {
        return new MartChanges(List.of(), List.of(), List.of());
    }
}
