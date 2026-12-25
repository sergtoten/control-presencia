package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.EmployeeSaved;

public interface EventPublisher {
    void publish(EmployeeSaved event);
}
