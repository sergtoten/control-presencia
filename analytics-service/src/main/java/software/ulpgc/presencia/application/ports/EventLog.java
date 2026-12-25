package software.ulpgc.presencia.application.ports;

import software.ulpgc.presencia.application.model.event.LakeEvent;

import java.util.List;

public interface EventLog {

    List<LakeEvent> readAll();
}
