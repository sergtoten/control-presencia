package software.ulpgc.presencia.application.ports.directory;

import software.ulpgc.presencia.application.model.Member;
import software.ulpgc.presencia.application.model.Role;

import java.util.List;
import java.util.Optional;

public interface MembershipDirectory {

    Optional<Role> roleOf(String personId, String organizationId);

    List<Member> membersOf(String organizationId);

}
