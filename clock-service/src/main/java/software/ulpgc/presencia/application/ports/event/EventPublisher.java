package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.ClockEvent;

public interface EventPublisher {

    void publish(ClockEvent event);

}
