package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.IncidentRegistered;

public interface EventListener {
    void on(IncidentRegistered event);
}
