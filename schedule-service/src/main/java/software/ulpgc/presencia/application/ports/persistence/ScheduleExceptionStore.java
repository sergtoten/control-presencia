package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.ScheduleException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScheduleExceptionStore {

    void save(ScheduleException exception, String createdBy);
    Optional<ScheduleException> findBy(String exceptionId);
    List<ScheduleException> exceptionsOn(String organizationId, LocalDate date);
    void delete(String exceptionId);

}
