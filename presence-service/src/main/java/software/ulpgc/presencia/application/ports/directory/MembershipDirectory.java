package software.ulpgc.presencia.application.ports.directory;

import java.util.Optional;

public interface MembershipDirectory {

    Optional<String> roleOf(String personId, String organizationId);

}
