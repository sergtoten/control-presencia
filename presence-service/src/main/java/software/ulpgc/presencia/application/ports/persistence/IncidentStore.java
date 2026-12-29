package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Incident;

import java.time.LocalDate;
import java.util.List;

public interface IncidentStore {

    void save(Incident incident);

    List<Incident> incidentsOf(String organizationId, String personId, LocalDate from, LocalDate to);
}
