package software.ulpgc.presencia.application.ports.event;


import software.ulpgc.presencia.application.model.event.ScheduleEvent;

public interface EventPublisher {
    void publish(ScheduleEvent event);
}
