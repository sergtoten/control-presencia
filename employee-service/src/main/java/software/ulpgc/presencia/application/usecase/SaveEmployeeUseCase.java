package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.EmployeeAccessRules;
import software.ulpgc.presencia.application.domain.rules.EmployeeNumbering;
import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.ContractTypeReader;
import software.ulpgc.presencia.application.usecase.input.EmployeeNumberReader;
import software.ulpgc.presencia.application.usecase.input.HireDateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.input.PositionReader;
import software.ulpgc.presencia.application.usecase.input.WorkplaceReader;
import software.ulpgc.presencia.application.usecase.support.EmployeeEvents;
import software.ulpgc.presencia.application.usecase.support.EmployeeView;
import software.ulpgc.presencia.application.usecase.support.EmployeeViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.Optional;

public class SaveEmployeeUseCase implements UseCase {

    private static final int NUMBERING_ATTEMPTS = 3;

    private final Clock clock;
    private final MembershipDirectory memberships;
    private final UserDirectory users;
    private final EmployeeStore employees;
    private final EventPublisher publisher;

    public SaveEmployeeUseCase(Clock clock, MembershipDirectory memberships, UserDirectory users,
                               EmployeeStore employees, EventPublisher publisher) {
        this.clock = clock;
        this.memberships = memberships;
        this.users = users;
        this.employees = employees;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        Optional<String> position = PositionReader.from(input);
        Optional<Optional<String>> employeeNumber = EmployeeNumberReader.optionalFrom(input);
        Optional<String> workplace = WorkplaceReader.from(input);
        Optional<String> contractType = ContractTypeReader.from(input);
        Optional<LocalDate> hireDate = HireDateReader.from(input);
        return validateAndSave(callerId, organizationId, personId, position,
                employeeNumber, workplace, contractType, hireDate);
    }

    private Output save(String callerId, Optional<String> typedNumber, Employee draft) {
        validateEdit(callerId, draft);
        Optional<String> number = typedNumber.or(() -> currentNumber(draft));
        Optional<Employee> saved = number.isPresent()
                ? store(draft.withNumber(number.get()))
                : storeWithNextNumber(draft);
        if (saved.isEmpty()) return UseCaseOutput.error(409, "Employee number already in use");
        publisher.publish(EmployeeEvents.saved(clock.now(), callerId, saved.get()));
        return respondWith(saved.get());
    }

    private Optional<String> currentNumber(Employee draft) {
        return employees.findBy(draft.personId(), draft.organizationId()).map(Employee::employeeNumber);
    }

    private Optional<Employee> store(Employee employee) {
        return employees.save(employee) ? Optional.of(employee) : Optional.empty();
    }

    // Another record can take the number between reading and saving: the unique key rejects it and we try again.
    private Optional<Employee> storeWithNextNumber(Employee draft) {
        for (int attempt = 0; attempt < NUMBERING_ATTEMPTS; attempt++) {
            String next = EmployeeNumbering.next(employees.numbersOf(draft.organizationId()));
            Optional<Employee> saved = store(draft.withNumber(next));
            if (saved.isPresent()) return saved;
        }
        return Optional.empty();
    }

    private void validateEdit(String callerId, Employee employee) {
        EmployeeAccessRules.validateEdit(
                memberships.roleOf(callerId, employee.organizationId()),
                memberships.roleOf(employee.personId(), employee.organizationId()));
    }

    private Output respondWith(Employee employee) {
        User user = users.findBy(employee.personId()).orElseThrow();
        return UseCaseOutput.body(200, EmployeeView.of(user, Optional.of(employee), true));
    }

    private Output validateAndSave(Optional<String> callerId, Optional<String> organizationId, Optional<String> personId,
                         Optional<String> position, Optional<Optional<String>> employeeNumber, Optional<String> workplace,
                         Optional<String> contractType, Optional<LocalDate> hireDate) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organization id", organizationId),
                        RequiredInput.field("person id", personId),
                        RequiredInput.field("position", position),
                        RequiredInput.field("employee number", employeeNumber),
                        RequiredInput.field("workplace", workplace),
                        RequiredInput.field("contract type", contractType),
                        RequiredInput.field("hire date", hireDate))
                .orElseGet(() -> EmployeeViolationOutput.guard(() -> save(callerId.get(), employeeNumber.get(), new Employee(
                        personId.get(), organizationId.get(), position.get(), null,
                        workplace.get(), contractType.get(), hireDate.get()))));
    }
}
