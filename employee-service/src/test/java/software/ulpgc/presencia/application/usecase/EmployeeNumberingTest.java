package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.model.Member;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeNumberingTest {

    private static final String ADMIN = UUID.randomUUID().toString();
    private static final String ORGANIZATION = UUID.randomUUID().toString();

    private final InMemoryEmployees employees = new InMemoryEmployees();
    private final SaveEmployeeUseCase save = new SaveEmployeeUseCase(
            () -> Instant.parse("2026-12-26T10:00:00Z"),
            memberships(),
            personId -> Optional.of(new User(personId, "00000000T", "Persona", "persona@ejemplo.test")),
            employees,
            event -> {
            });

    @Test
    void theFirstNumberIsE001() {
        assertThat(numberAfterSaving(newPerson(), "")).isEqualTo("E-001");
    }

    @Test
    void followsTheHighestNumberEvenWithGaps() {
        numberAfterSaving(newPerson(), "E-001");
        numberAfterSaving(newPerson(), "E-005");

        assertThat(numberAfterSaving(newPerson(), "")).isEqualTo("E-006");
    }

    @Test
    void numbersTypedByHandDoNotCount() {
        numberAfterSaving(newPerson(), "X-77");

        assertThat(numberAfterSaving(newPerson(), "")).isEqualTo("E-001");
    }

    @Test
    void editingWithoutANumberKeepsTheCurrentOne() {
        String person = newPerson();
        numberAfterSaving(person, "X-77");

        assertThat(numberAfterSaving(person, "")).isEqualTo("X-77");
    }

    @Test
    void triesTheNextNumberIfSomeoneTakesItWhileSaving() {
        employees.takeBeforeSaving = "E-001";

        assertThat(numberAfterSaving(newPerson(), "")).isEqualTo("E-002");
    }

    private static String newPerson() {
        return UUID.randomUUID().toString();
    }

    private String numberAfterSaving(String personId, String number) {
        Map<String, String> form = Map.of("callerId", ADMIN, "organizationId", ORGANIZATION, "personId", personId,
                "position", "Cajero", "employeeNumber", number, "workplace", "Tienda",
                "contractType", "Temporal", "hireDate", "2026-01-12");
        UseCaseOutput output = (UseCaseOutput) save.execute(form::get);
        assertThat(output.status()).isEqualTo(200);
        return employees.findBy(personId, ORGANIZATION).orElseThrow().employeeNumber();
    }

    private static MembershipDirectory memberships() {
        return new MembershipDirectory() {
            @Override
            public Optional<Role> roleOf(String personId, String organizationId) {
                return Optional.of(personId.equals(ADMIN) ? Role.ADMIN : Role.EMPLOYEE);
            }

            @Override
            public List<Member> membersOf(String organizationId) {
                return List.of();
            }
        };
    }

    private static class InMemoryEmployees implements EmployeeStore {

        private final Map<String, Employee> records = new HashMap<>();
        private String takeBeforeSaving;

        @Override
        public boolean save(Employee employee) {
            if (takeBeforeSaving != null) takeByAnotherPerson(employee.organizationId());
            boolean taken = records.values().stream()
                    .anyMatch(other -> !other.personId().equals(employee.personId())
                            && other.employeeNumber().equals(employee.employeeNumber()));
            if (!taken) records.put(employee.personId(), employee);
            return !taken;
        }

        private void takeByAnotherPerson(String organizationId) {
            records.put("other", new Employee("other", organizationId, "Cajero", takeBeforeSaving,
                    "Tienda", "Temporal", null));
            takeBeforeSaving = null;
        }

        @Override
        public Optional<Employee> findBy(String personId, String organizationId) {
            return Optional.ofNullable(records.get(personId));
        }

        @Override
        public List<String> numbersOf(String organizationId) {
            return new ArrayList<>(records.values().stream().map(Employee::employeeNumber).toList());
        }
    }
}
