package software.ulpgc.presencia.application.ports.directory;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.LocalDate;
import java.util.List;

public interface ExpectedSlotsDirectory {

    List<ExpectedSlot> slotsOf(String callerId, String organizationId, String personId, LocalDate date);

}
