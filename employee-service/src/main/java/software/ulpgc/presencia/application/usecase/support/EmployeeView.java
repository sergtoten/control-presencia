package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.model.User;

import java.util.Optional;

public record EmployeeView(String personId, String name, String email, String dni,
                           String position, String employeeNumber, String workplace,
                           String contractType, String hireDate) {

    public static EmployeeView of(User user, Optional<Employee> employee, boolean showDni) {
        return new EmployeeView(user.id(), user.name(), user.email(), showDni ? user.dni() : null,
                employee.map(Employee::position).orElse(null),
                employee.map(Employee::employeeNumber).orElse(null),
                employee.map(Employee::workplace).orElse(null),
                employee.map(Employee::contractType).orElse(null),
                employee.map(record -> record.hireDate().toString()).orElse(null));
    }
}
