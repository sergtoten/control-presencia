package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.ClockCode;

public interface ClockCodeStore {
    boolean save(ClockCode clockCode);
    ClockCode findBy(String organizationId,  String code);
    void delete(String organizationId,  String code);
}
