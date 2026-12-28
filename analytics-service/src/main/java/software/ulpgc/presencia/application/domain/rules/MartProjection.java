package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.rules.support.MartRows;
import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.model.event.ClockPunched;
import software.ulpgc.presencia.application.model.event.ClockRefused;
import software.ulpgc.presencia.application.model.event.IncidentRecorded;
import software.ulpgc.presencia.application.model.event.LakeEvent;
import software.ulpgc.presencia.application.model.event.OtherActivity;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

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
            case ClockPunched punch -> MartRows.punch(organizationId, punch, day, activity);
            case ClockRefused refused -> MartRows.rejection(organizationId, refused, day, activity);
            case IncidentRecorded incident -> MartRows.incident(organizationId, incident, activity);
            case OtherActivity _ -> MartRows.activityOnly(activity);
        };
    }
}