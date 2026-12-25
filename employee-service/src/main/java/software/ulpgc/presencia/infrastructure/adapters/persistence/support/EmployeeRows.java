package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import software.ulpgc.presencia.application.model.Employee;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class EmployeeRows {


    public static int write(PreparedStatement statement, Employee employee) throws SQLException {
        statement.setString(1, employee.position());
        statement.setString(2, employee.employeeNumber());
        statement.setString(3, employee.workplace());
        statement.setString(4, employee.contractType());
        statement.setObject(5, employee.hireDate());
        statement.setString(6, employee.organizationId());
        statement.setString(7, employee.personId());
        return statement.executeUpdate();
    }

    public static Optional<Employee> toEmlpoyee(ResultSet resultSet, String personId, String organizationId) throws SQLException {
        return Optional.of(new Employee(personId, organizationId,
                resultSet.getString("position"),
                resultSet.getString("employee_number"),
                resultSet.getString("workplace"),
                resultSet.getString("contract_type"),
                resultSet.getObject("hire_date", LocalDate.class)));
    }
}
