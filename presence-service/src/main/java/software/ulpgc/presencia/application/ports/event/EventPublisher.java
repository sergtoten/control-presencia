package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.IncidentRegistered;

public interface EventPublisher {

    void publish(IncidentRegistered event);

}
