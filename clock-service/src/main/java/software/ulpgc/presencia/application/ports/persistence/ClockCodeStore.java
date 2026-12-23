package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.ClockCode;

import java.util.Optional;

public interface ClockCodeStore {
    boolean save(ClockCode clockCode);
    Optional<ClockCode> findBy(String organizationId, String code);
    void delete(String organizationId,  String code);
}
