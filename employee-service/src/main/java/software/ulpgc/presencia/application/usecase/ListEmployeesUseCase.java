package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.EmployeeAccessRules;
import software.ulpgc.presencia.application.model.Member;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.EmployeeView;
import software.ulpgc.presencia.application.usecase.support.EmployeeViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.List;
import java.util.Optional;

public class ListEmployeesUseCase implements UseCase {

    private final MembershipDirectory memberships;
    private final UserDirectory users;
    private final EmployeeStore employees;

    public ListEmployeesUseCase(MembershipDirectory memberships, UserDirectory users, EmployeeStore employees) {
        this.memberships = memberships;
        this.users = users;
        this.employees = employees;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        return validateAndList(callerId, organizationId);
    }

    private Output validateAndList(Optional<String> callerId, Optional<String> organizationId) {
        return RequiredInput.check(callerId, RequiredInput.field("organization id", organizationId))
                .orElseGet(() -> EmployeeViolationOutput.guard(() ->
                        list(callerId.get(), organizationId.get())));
    }

    private Output list(String callerId, String organizationId) {
        List<Member> members = memberships.membersOf(organizationId);
        Optional<Role> callerRole = roleAmong(callerId, members);
        EmployeeAccessRules.validateList(callerRole);
        return responseWith(members, callerId, organizationId,  callerRole);
    }

    private Output responseWith(List<Member> members, String callerId, String organizationId, Optional<Role> callerRole) {
        return UseCaseOutput.body(200, members.stream()
                .map(member -> viewOf(callerId, callerRole.orElseThrow(), organizationId, member.personId()))
                .toList());
    }

    private EmployeeView viewOf(String callerId, Role callerRole, String organizationId, String personId) {
        return EmployeeView.of(users.findBy(personId).orElseThrow(),
                employees.findBy(personId, organizationId),
                EmployeeAccessRules.canSeeDni(callerId, callerRole, personId));
    }

    private Optional<Role> roleAmong(String callerId, List<Member> members) {
        return members.stream()
                .filter(member -> member.personId().equals(callerId))
                .map(Member::role)
                .findFirst();
    }
}
