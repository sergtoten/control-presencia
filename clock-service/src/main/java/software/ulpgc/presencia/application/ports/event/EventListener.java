package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.ClockEvent;

public interface EventListener {
    void on(ClockEvent event);
}
