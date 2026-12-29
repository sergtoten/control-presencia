package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.EmployeeAccessRules;
import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.EmployeeForm;
import software.ulpgc.presencia.application.usecase.support.EmployeeEvents;
import software.ulpgc.presencia.application.usecase.support.EmployeeSaver;
import software.ulpgc.presencia.application.usecase.support.EmployeeView;
import software.ulpgc.presencia.application.usecase.support.EmployeeViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Optional;

public class SaveEmployeeUseCase implements UseCase {

    private final Clock clock;
    private final MembershipDirectory memberships;
    private final UserDirectory users;
    private final EmployeeSaver saver;
    private final EventPublisher publisher;

    public SaveEmployeeUseCase(Clock clock, MembershipDirectory memberships, UserDirectory users,
                               EmployeeStore employees, EventPublisher publisher) {
        this.clock = clock;
        this.memberships = memberships;
        this.users = users;
        this.saver = new EmployeeSaver(employees);
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        EmployeeForm form = EmployeeForm.from(input);
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> EmployeeViolationOutput.guard(() ->
                        save(callerId.get(), form.typedNumber(), form.draft())));
    }

    private Output save(String callerId, Optional<String> typedNumber, Employee draft) {
        validateEdit(callerId, draft);
        return saver.save(draft, typedNumber)
                .map(saved -> publishAndRespond(callerId, saved))
                .orElseGet(() -> UseCaseOutput.error(409, "Employee number already in use"));
    }

    private void validateEdit(String callerId, Employee employee) {
        EmployeeAccessRules.validateEdit(
                memberships.roleOf(callerId, employee.organizationId()),
                memberships.roleOf(employee.personId(), employee.organizationId()));
    }

    private Output publishAndRespond(String callerId, Employee employee) {
        publisher.publish(EmployeeEvents.saved(clock.now(), callerId, employee));
        User user = users.findBy(employee.personId()).orElseThrow();
        return UseCaseOutput.body(200, EmployeeView.of(user, Optional.of(employee), true));
    }
}
