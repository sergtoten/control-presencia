package software.ulpgc.presencia.application.ports.directory;

import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public interface PunchDirectory {

    List<Punch> punchOf(String callerId, String organizationId, String personId, LocalDate from, LocalDate to);

}
