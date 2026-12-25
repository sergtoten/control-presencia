package software.ulpgc.presencia.application.ports;

import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.IssuedCode;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.Status;

public interface ClockGateway {

    Status statusOf(Session session, String organizationId);

    void punch(Session session, String organizationId, ClockType type, ClockOrigin origin, String code);

    IssuedCode issueCode(Session session, String organizationId);
}
