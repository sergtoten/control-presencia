package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Incident;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IncidentStore {

    boolean save(Incident incident);

    Optional<Incident> findBy(String id);

    List<Incident> incidentsOf(String organizationId, String personId, LocalDate from, LocalDate to);
}
