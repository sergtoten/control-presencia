package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeStore {

    /** Creates or updates the record; false if another person already has that employee number. */
    boolean save(Employee employee);

    Optional<Employee> findBy(String personId, String organizationId);

    List<String> numbersOf(String organizationId);
}
