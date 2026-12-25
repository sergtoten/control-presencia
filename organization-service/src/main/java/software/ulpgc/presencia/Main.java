package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.AddMemberUseCase;
import software.ulpgc.presencia.application.usecase.ChangeMemberRoleUseCase;
import software.ulpgc.presencia.application.usecase.CreateOrganizationUseCase;
import software.ulpgc.presencia.application.usecase.GetMemberRoleUseCase;
import software.ulpgc.presencia.application.usecase.ListMemberRolesUseCase;
import software.ulpgc.presencia.application.usecase.ListMembersUseCase;
import software.ulpgc.presencia.application.usecase.ListMyOrganizationsUseCase;
import software.ulpgc.presencia.application.usecase.RemoveMemberUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;

import java.sql.SQLException;

public class Main {

    static void main() {
        Settings settings = Settings.fromEnvironment();
        Javalin.create(config -> {
            try {
                init(config, settings);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) throws SQLException {
        OrganizationStore organizations = Assembly.organizationStore(settings);
        MembershipStore memberships = Assembly.membershipStore(settings);
        UserDirectory directory = Assembly.userDirectory(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        Clock clock = new SystemClock();

        UseCase createOrganization = new CreateOrganizationUseCase(clock, organizations, memberships, events);
        UseCase listMyOrganizations = new ListMyOrganizationsUseCase(memberships, organizations);
        UseCase listMembers = new ListMembersUseCase(memberships);
        UseCase addMember = new AddMemberUseCase(clock, memberships, directory, events);
        UseCase changeMemberRole = new ChangeMemberRoleUseCase(clock, memberships, events);
        UseCase removeMember = new RemoveMemberUseCase(clock, memberships, events);
        UseCase getMemberRole = new GetMemberRoleUseCase(memberships);
        UseCase listMemberRoles = new ListMemberRolesUseCase(memberships);

        JavalinOutput output = Assembly.javalinOutput();

        routes(config, createOrganization, listMyOrganizations, listMembers, addMember, changeMemberRole,
                removeMember, getMemberRole, listMemberRoles, output);
    }

    static void routes(JavalinConfig config, UseCase createOrganization, UseCase listMyOrganizations,
                       UseCase listMembers, UseCase addMember, UseCase changeMemberRole,
                       UseCase removeMember, UseCase getMemberRole, UseCase listMemberRoles,
                       JavalinOutput output) {
        config.routes.post("/organizations", c -> execute(c, createOrganization, output));
        config.routes.get("/organizations", c -> execute(c, listMyOrganizations, output));
        config.routes.get("/organizations/{organizationId}/members", c -> execute(c, listMembers, output));
        config.routes.post("/organizations/{organizationId}/members", c -> execute(c, addMember, output));
        config.routes.put("/organizations/{organizationId}/members/{memberId}/role", c -> execute(c, changeMemberRole, output));
        config.routes.delete("/organizations/{organizationId}/members/{memberId}", c -> execute(c, removeMember, output));
        config.routes.get("/internal/organizations/{organizationId}/members/{memberId}/role", c -> execute(c, getMemberRole, output));
        config.routes.get("/internal/organizations/{organizationId}/members", c -> execute(c, listMemberRoles, output));
    }

    private static void execute(Context context, UseCase operation, JavalinOutput output) {
        output.write(context, operation.execute(new JavalinInput(context)));
    }
}
