package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface AnalyticsStore {

    Set<String> processedEventIds();

    /** Adds the changes and marks the event as processed, all or nothing. */
    void apply(String eventId, MartChanges changes);

    List<AttendanceDay> attendance(String organizationId, LocalDate from, LocalDate to);

    List<ActivityCount> activity(String organizationId, LocalDate from, LocalDate to);

    /** Incidents of the months touched by the period. */
    List<IncidentCount> incidents(String organizationId, LocalDate from, LocalDate to);
}
