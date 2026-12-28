package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.EmployeeAccessRules;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.support.EmployeeView;
import software.ulpgc.presencia.application.usecase.support.EmployeeViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Optional;

public class GetEmployeeUseCase implements UseCase {

    private final MembershipDirectory memberships;
    private final UserDirectory users;
    private final EmployeeStore employees;

    public GetEmployeeUseCase(MembershipDirectory memberships, UserDirectory users, EmployeeStore employees) {
        this.memberships = memberships;
        this.users = users;
        this.employees = employees;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        return validateAndFind(callerId, organizationId, personId);
    }

    private Output validateAndFind(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> personId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organization id", organizationId),
                        RequiredInput.field("person id", personId))
                .orElseGet(() -> EmployeeViolationOutput.guard(() ->
                        find(callerId.get(), organizationId.get(), personId.get())));
    }

    private Output find(String callerId, String organizationId, String personId) {
        Role callerRole = validateRead(callerId, organizationId, personId);
        return UseCaseOutput.body(200, viewOf(callerId, callerRole, organizationId, personId));
    }

    private Role validateRead(String callerId, String organizationId, String personId) {
        Optional<Role> callerRole = memberships.roleOf(callerId, organizationId);
        EmployeeAccessRules.validateRead(callerId, callerRole, personId,
                memberships.roleOf(personId, organizationId));
        return callerRole.orElseThrow();
    }

    private EmployeeView viewOf(String callerId, Role callerRole, String organizationId, String personId) {
        User user = users.findBy(personId).orElseThrow();
        boolean showDni = EmployeeAccessRules.canSeeDni(callerId, callerRole, personId);
        return EmployeeView.of(user, employees.findBy(personId, organizationId), showDni);
    }
}
