package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Punch;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PunchStore {

    boolean save(Punch punch);
    Optional<Punch> lastOf(String organizationId, String personId);

    List<Punch> punchOf( String organizationId, String personId, Instant from, Instant to);

}
