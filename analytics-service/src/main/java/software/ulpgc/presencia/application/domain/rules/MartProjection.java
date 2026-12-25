package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.model.event.ClockPunched;
import software.ulpgc.presencia.application.model.event.ClockRefused;
import software.ulpgc.presencia.application.model.event.IncidentRecorded;
import software.ulpgc.presencia.application.model.event.LakeEvent;
import software.ulpgc.presencia.application.model.event.OtherActivity;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

/** Says what each event adds to the marts. Events without an organization add nothing. */
public class MartProjection {

    private final ZoneId zone;

    public MartProjection(ZoneId zone) {
        this.zone = zone;
    }

    public MartChanges of(LakeEvent event) {
        return event.organizationId()
                .map(organizationId -> changes(organizationId, event))
                .orElseGet(MartChanges::none);
    }

    private MartChanges changes(String organizationId, LakeEvent event) {
        LocalDate day = LocalDate.ofInstant(event.occurredAt(), zone);
        List<ActivityCount> activity = List.of(new ActivityCount(organizationId, day, event.type(), 1));
        return switch (event) {
            case ClockPunched punch -> new MartChanges(
                    List.of(new AttendanceDay(organizationId, punch.personId(), day,
                            punch.entry() ? 1 : 0, punch.entry() ? 0 : 1,
                            punch.qr() ? 1 : 0, punch.qr() ? 0 : 1, 0)),
                    activity, List.of());
            case ClockRefused refused -> new MartChanges(
                    List.of(new AttendanceDay(organizationId, refused.personId(), day, 0, 0, 0, 0, 1)),
                    activity, List.of());
            case IncidentRecorded incident -> new MartChanges(List.of(), activity,
                    List.of(new IncidentCount(organizationId, incident.personId(),
                            YearMonth.from(incident.date()), incident.incidentType(), 1)));
            case OtherActivity other -> new MartChanges(List.of(), activity, List.of());
        };
    }
}
