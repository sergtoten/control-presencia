package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.domain.rules.MartProjection;
import software.ulpgc.presencia.application.model.event.LakeEvent;
import software.ulpgc.presencia.application.ports.EventLog;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;

import java.util.Set;


public class MartProjector {

    private final EventLog log;
    private final AnalyticsStore store;
    private final MartProjection projection;

    public MartProjector(EventLog log, AnalyticsStore store, MartProjection projection) {
        this.log = log;
        this.store = store;
        this.projection = projection;
    }

    public synchronized void catchUp() {
        Set<String> done = store.processedEventIds();
        for (LakeEvent event : log.readAll()) {
            if (done.add(event.eventId())) store.apply(event.eventId(), projection.of(event));
        }
    }
}
