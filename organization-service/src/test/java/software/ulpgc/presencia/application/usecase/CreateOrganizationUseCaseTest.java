package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.OrganizationCreated;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateOrganizationUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");
    private static final String CALLER = "11111111-2222-3333-4444-555555555555";

    private final InMemoryOrganizationStore organizations = new InMemoryOrganizationStore();
    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final List<OrganizationEvent> events = new ArrayList<>();
    private final CreateOrganizationUseCase useCase =
            new CreateOrganizationUseCase(() -> NOW, organizations, memberships, events::add);

    @Test
    void createsTheOrganizationAndRespondsWithItsId() {
        UseCase.Output output = useCase.execute(input(CALLER, "Mercadona"));

        Organization saved = organizations.saved.getFirst();
        assertThat(output.status()).isEqualTo(201);
        assertThat(body(output)).isEqualTo("{\"organizationId\":\"" + saved.organizationId() + "\"}");
        assertThat(saved.name()).isEqualTo("Mercadona");
        assertThat(saved.createdBy()).isEqualTo(CALLER);
        assertThat(saved.createdAt()).isEqualTo(NOW);
    }

    @Test
    void savesTheCreatorAsAdminOfTheNewOrganization() {
        useCase.execute(input(CALLER, "Mercadona"));

        Organization saved = organizations.saved.getFirst();
        assertThat(memberships.saved).containsExactly(Membership.create(CALLER, saved.organizationId(), Role.ADMIN, NOW));
    }

    @Test
    void publishesOrganizationCreatedWithTheCreator() {
        useCase.execute(input(CALLER, "Mercadona"));

        Organization saved = organizations.saved.getFirst();
        assertThat(events).hasSize(1);
        OrganizationCreated event = (OrganizationCreated) events.getFirst();
        assertThat(event.personId()).isEqualTo(CALLER);
        assertThat(event.organizationId()).isEqualTo(saved.organizationId());
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void rejectsAMissingCallerWithoutSavingOrPublishing() {
        UseCase.Output output = useCase.execute(input(null, "Mercadona"));

        assertThat(output.status()).isEqualTo(401);
        assertNothingHappened();
    }

    @Test
    void rejectsAMissingNameWithoutSavingOrPublishing() {
        UseCase.Output output = useCase.execute(input(CALLER, null));

        assertThat(output.status()).isEqualTo(400);
        assertNothingHappened();
    }

    @Test
    void rejectsAMalformedNameWithoutSavingOrPublishing() {
        UseCase.Output output = useCase.execute(input(CALLER, "<script>"));

        assertThat(output.status()).isEqualTo(400);
        assertNothingHappened();
    }

    @Test
    void rejectsADuplicatedNameWithoutSavingTheMembershipOrPublishing() {
        useCase.execute(input(CALLER, "Mercadona"));
        memberships.saved.clear();
        events.clear();

        UseCase.Output output = useCase.execute(input(CALLER, "Mercadona"));

        assertThat(output.status()).isEqualTo(409);
        assertThat(organizations.saved).hasSize(1);
        assertThat(memberships.saved).isEmpty();
        assertThat(events).isEmpty();
    }

    private void assertNothingHappened() {
        assertThat(organizations.saved).isEmpty();
        assertThat(memberships.saved).isEmpty();
        assertThat(events).isEmpty();
    }

    private static UseCase.Input input(String callerId, String name) {
        Map<String, String> values = new HashMap<>();
        values.put("callerId", callerId);
        values.put("name", name);
        return values::get;
    }

    private static String body(UseCase.Output output) {
        return new com.google.gson.Gson().toJson(output.body());
    }

    private static class InMemoryOrganizationStore implements OrganizationStore {
        final List<Organization> saved = new ArrayList<>();

        @Override
        public boolean save(Organization organization) {
            if (saved.stream().anyMatch(o -> o.name().equals(organization.name()))) return false;
            saved.add(organization);
            return true;
        }

        @Override
        public Optional<Organization> findById(String organizationId) {
            return saved.stream().filter(o -> o.organizationId().equals(organizationId)).findFirst();
        }
    }
}
