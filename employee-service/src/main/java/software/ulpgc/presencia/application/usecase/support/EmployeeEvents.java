package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.model.event.EmployeeSaved;

import java.time.Instant;
import java.util.UUID;

public final class EmployeeEvents {

    private EmployeeEvents() {
    }

    public static EmployeeSaved saved(Instant now, String callerId, Employee employee) {
        return new EmployeeSaved(UUID.randomUUID().toString(), now, callerId,
                employee.organizationId(), employee.personId());
    }
}
