package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.rules.EmployeeNumbering;
import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;

import java.util.Optional;

public class EmployeeSaver {

    private static final int NUMBERING_ATTEMPTS = 3;

    private final EmployeeStore employees;

    public EmployeeSaver(EmployeeStore employees) {
        this.employees = employees;
    }

    public Optional<Employee> save(Employee draft, Optional<String> typedNumber) {
        Optional<String> number = typedNumber.or(() -> currentNumber(draft));
        return number.isPresent()
                ? store(draft.withNumber(number.get()))
                : storeWithNextNumber(draft);
    }

    private Optional<String> currentNumber(Employee draft) {
        return employees.findBy(draft.personId(), draft.organizationId()).map(Employee::employeeNumber);
    }

    private Optional<Employee> store(Employee employee) {
        return employees.save(employee) ? Optional.of(employee) : Optional.empty();
    }

    private Optional<Employee> storeWithNextNumber(Employee draft) {
        for (int attempt = 0; attempt < NUMBERING_ATTEMPTS; attempt++) {
            String next = EmployeeNumbering.next(employees.numbersOf(draft.organizationId()));
            Optional<Employee> saved = store(draft.withNumber(next));
            if (saved.isPresent()) return saved;
        }
        return Optional.empty();
    }
}
