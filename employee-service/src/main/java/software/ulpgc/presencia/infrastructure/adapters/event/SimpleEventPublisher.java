package software.ulpgc.presencia.infrastructure.adapters.event;

import software.ulpgc.presencia.application.model.event.EmployeeSaved;
import software.ulpgc.presencia.application.ports.event.EventListener;
import software.ulpgc.presencia.application.ports.event.EventPublisher;

import java.util.ArrayList;
import java.util.List;

public class SimpleEventPublisher implements EventPublisher {

    private final List<EventListener> listeners = new ArrayList<>();

    public void subscribe(EventListener listener) {
        listeners.add(listener);
    }

    @Override
    public void publish(EmployeeSaved event) {
        listeners.forEach(listener -> listener.on(event));
    }
}
