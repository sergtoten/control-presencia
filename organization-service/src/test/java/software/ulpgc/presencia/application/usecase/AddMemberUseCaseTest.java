package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.MemberAdded;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AddMemberUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");
    private static final String ORGANIZATION = "00000000-0000-0000-0000-0000000000aa";
    private static final String ADMIN = "11111111-1111-1111-1111-111111111111";
    private static final String EMPLOYEE = "22222222-2222-2222-2222-222222222222";
    private static final String NEW_PERSON = "33333333-3333-3333-3333-333333333333";
    private static final String STRANGER = "44444444-4444-4444-4444-444444444444";
    private static final String NEW_PERSON_DNI = "11111111H";

    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final Map<String, String> people = new HashMap<>(Map.of(NEW_PERSON_DNI, NEW_PERSON));
    private final List<OrganizationEvent> events = new ArrayList<>();
    private final AddMemberUseCase useCase = new AddMemberUseCase(
            () -> NOW, memberships, dni -> Optional.ofNullable(people.get(dni)), events::add);

    AddMemberUseCaseTest() {
        memberships.saved.add(member(ADMIN, Role.ADMIN));
        memberships.saved.add(member(EMPLOYEE, Role.EMPLOYEE));
    }

    @Test
    void adminAddsAnEmployeeAndRespondsCreated() {
        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, NEW_PERSON_DNI, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(201);
        assertThat(body(output)).isEqualTo("{\"organizationId\":\"" + ORGANIZATION + "\",\"memberId\":\""
                + NEW_PERSON + "\",\"role\":\"EMPLOYEE\"}");
    }

    @Test
    void savesTheNewMembershipWithTheGivenRole() {
        useCase.execute(input(ADMIN, ORGANIZATION, NEW_PERSON_DNI, "MANAGER"));

        assertThat(memberships.find(NEW_PERSON, ORGANIZATION))
                .contains(Membership.create(NEW_PERSON, ORGANIZATION, Role.MANAGER, NOW));
    }

    @Test
    void publishesMemberAddedWithTheCallerAsActor() {
        useCase.execute(input(ADMIN, ORGANIZATION, NEW_PERSON_DNI, "EMPLOYEE"));

        assertThat(events).hasSize(1);
        MemberAdded event = (MemberAdded) events.getFirst();
        assertThat(event.personId()).isEqualTo(ADMIN);
        assertThat(event.organizationId()).isEqualTo(ORGANIZATION);
        assertThat(event.memberId()).isEqualTo(NEW_PERSON);
        assertThat(event.role()).isEqualTo(Role.EMPLOYEE);
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void rejectsAMissingCaller() {
        UseCase.Output output = useCase.execute(input(null, ORGANIZATION, NEW_PERSON_DNI, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(401);
        assertNothingChanged();
    }

    @Test
    void rejectsAMissingOrganizationId() {
        UseCase.Output output = useCase.execute(input(ADMIN, null, NEW_PERSON_DNI, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(400);
        assertNothingChanged();
    }

    @Test
    void rejectsAMalformedDni() {
        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, "12345678A", "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(400);
        assertNothingChanged();
    }

    @Test
    void rejectsAMissingRole() {
        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, NEW_PERSON_DNI, null));

        assertThat(output.status()).isEqualTo(400);
        assertNothingChanged();
    }

    @Test
    void rejectsAnUnknownRole() {
        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, NEW_PERSON_DNI, "OWNER"));

        assertThat(output.status()).isEqualTo(400);
        assertNothingChanged();
    }

    @Test
    void rejectsADniOfAPersonWhoDoesNotExist() {
        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, "22222222J", "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(404);
        assertNothingChanged();
    }

    @Test
    void rejectsACallerWhoIsNotAMember() {
        UseCase.Output output = useCase.execute(input(STRANGER, ORGANIZATION, NEW_PERSON_DNI, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(404);
        assertNothingChanged();
    }

    @Test
    void rejectsACallerWhoIsNotAnAdmin() {
        UseCase.Output output = useCase.execute(input(EMPLOYEE, ORGANIZATION, NEW_PERSON_DNI, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(403);
        assertNothingChanged();
    }

    @Test
    void rejectsAPersonWhoIsAlreadyAMember() {
        people.put("22222222J", EMPLOYEE);

        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, "22222222J", "MANAGER"));

        assertThat(output.status()).isEqualTo(409);
        assertNothingChanged();
    }

    @Test
    void rejectsAThirdAdmin() {
        memberships.saved.add(member("55555555-5555-5555-5555-555555555555", Role.ADMIN));

        UseCase.Output output = useCase.execute(input(ADMIN, ORGANIZATION, NEW_PERSON_DNI, "ADMIN"));

        assertThat(output.status()).isEqualTo(409);
        assertThat(memberships.find(NEW_PERSON, ORGANIZATION)).isEmpty();
        assertThat(events).isEmpty();
    }

    private void assertNothingChanged() {
        assertThat(memberships.find(NEW_PERSON, ORGANIZATION)).isEmpty();
        assertThat(memberships.saved).hasSize(2);
        assertThat(events).isEmpty();
    }

    private static Membership member(String personId, Role role) {
        return Membership.create(personId, ORGANIZATION, role, NOW.minusSeconds(3600));
    }

    private static UseCase.Input input(String callerId, String organizationId, String dni, String role) {
        Map<String, String> values = new HashMap<>();
        values.put("callerId", callerId);
        values.put("organizationId", organizationId);
        values.put("dni", dni);
        values.put("role", role);
        return values::get;
    }

    private static String body(UseCase.Output output) {
        return new com.google.gson.Gson().toJson(output.body());
    }
}
