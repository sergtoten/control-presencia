package software.ulpgc.presencia.application.ports;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;

import java.util.List;

public interface AccountGateway {

    Session login(String identifier, String password);

    void logout(Session session);

    List<Organization> organizationsOf(Session session);
}
