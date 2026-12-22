package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Punch;

import java.util.Optional;

public interface PunchStore {

    boolean save(Punch punch);
    Optional<Punch> lastOf(String organizationId, String personId);

}
