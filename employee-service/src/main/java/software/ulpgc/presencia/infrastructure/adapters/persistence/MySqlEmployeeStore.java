package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.support.EmployeeRows;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlEmployeeStore implements EmployeeStore {

    private static final int DUPLICATE_KEY = 1062;

    private static final String UPDATE = """
            UPDATE employees
            SET position = ?, employee_number = ?, workplace = ?, contract_type = ?, hire_date = ?
            WHERE organization_id = ? AND person_id = ?""";
    private static final String INSERT = """
            INSERT INTO employees
            (position, employee_number, workplace, contract_type, hire_date, organization_id, person_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";
    private static final String SELECT = """
            SELECT position, employee_number, workplace, contract_type, hire_date
            FROM employees WHERE organization_id = ? AND person_id = ?""";
    private static final String SELECT_NUMBERS = """
            SELECT employee_number FROM employees WHERE organization_id = ?""";

    private final PreparedStatement update;
    private final PreparedStatement insert;
    private final PreparedStatement select;
    private final PreparedStatement selectNumbers;

    private MySqlEmployeeStore(Connection connection) throws SQLException {
        this.update = connection.prepareStatement(UPDATE);
        this.insert = connection.prepareStatement(INSERT);
        this.select = connection.prepareStatement(SELECT);
        this.selectNumbers = connection.prepareStatement(SELECT_NUMBERS);
    }

    public static MySqlEmployeeStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlEmployeeStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized boolean save(Employee employee) {
        return Sql.query(() -> {
            try {
                if (EmployeeRows.write(update, employee) == 0) EmployeeRows.write(insert, employee);
                return true;
            } catch (SQLException e) {
                if (e.getErrorCode() == DUPLICATE_KEY) return false;
                throw e;
            }
        });
    }

    @Override
    public synchronized Optional<Employee> findBy(String personId, String organizationId) {
        return Sql.query(() -> {
            select.setString(1, organizationId);
            select.setString(2, personId);
            try (ResultSet resultSet = select.executeQuery()) {
                return !resultSet.next() ? Optional.empty() : EmployeeRows.toEmlpoyee(resultSet, personId, organizationId);
            }
        });
    }

    @Override
    public synchronized List<String> numbersOf(String organizationId) {
        return Sql.query(() -> {
            selectNumbers.setString(1, organizationId);
            try (ResultSet resultSet = selectNumbers.executeQuery()) {
                List<String> numbers = new ArrayList<>();
                while (resultSet.next()) numbers.add(resultSet.getString("employee_number"));
                return numbers;
            }
        });
    }

}
