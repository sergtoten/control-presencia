package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.event.LoggedIn;
import software.ulpgc.presencia.application.model.event.LoginFailed;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class LoginUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    private InMemorySessionStore sessions;
    private RecordingEventPublisher publisher;
    private List<String> verifiedHashes;
    private List<String> lookedUpIdentifiers;
    private LoginUseCase useCase;

    @BeforeEach
    void setUp() {
        sessions = new InMemorySessionStore();
        publisher = new RecordingEventPublisher();
        verifiedHashes = new ArrayList<>();
        lookedUpIdentifiers = new ArrayList<>();
        useCase = createUseCase();
    }

    @Test
    void logsInAndReturnsTokenAndPersonId() {
        UseCase.Output output = useCase.execute(input("12345678Z", "secret123"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("{\"token\":\"token-1\",\"personId\":\"person-1\"}");
    }

    @Test
    void savesSessionWithClockTimeAnd24HourDuration() {
        useCase.execute(input("12345678Z", "secret123"));

        Session session = sessions.sessions.get("token-1");
        assertThat(session.personId()).isEqualTo("person-1");
        assertThat(session.createdAt()).isEqualTo(NOW);
        assertThat(session.expiresAt()).isEqualTo(NOW.plus(Duration.ofHours(24)));
    }

    @Test
    void publishesLoggedInEvent() {
        useCase.execute(input("12345678Z", "secret123"));

        assertThat(publisher.events).hasSize(1);
        LoggedIn event = (LoggedIn) publisher.events.getFirst();
        assertThat(event.personId()).isEqualTo("person-1");
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void looksUpTheNormalizedIdentifier() {
        UseCase.Output output = useCase.execute(input(" 12345678z ", "secret123"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(lookedUpIdentifiers).containsExactly("12345678Z");
    }

    @Test
    void logsInWithEmail() {
        UseCase.Output output = useCase.execute(input("Ana@Example.com", "secret123"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).contains("\"personId\":\"person-1\"");
    }

    @Test
    void rejectsMissingIdentifierWithoutSideEffects() {
        UseCase.Output output = useCase.execute(input(null, "secret123"));

        assertThat(output.status()).isEqualTo(400);
        assertNothingHappened();
    }

    @Test
    void rejectsMissingPasswordWithoutSideEffects() {
        UseCase.Output output = useCase.execute(input("12345678Z", null));

        assertThat(output.status()).isEqualTo(400);
        assertNothingHappened();
    }

    @Test
    void rejectsUnknownPersonWithoutSessionOrEvent() {
        UseCase.Output output = useCase.execute(input("99999999R", "secret123"));

        assertThat(output.status()).isEqualTo(401);
        assertThat(sessions.sessions).isEmpty();
        assertThat(publisher.events).isEmpty();
    }

    @Test
    void verifiesAgainstADummyHashWhenPersonIsUnknown() {
        useCase.execute(input("99999999R", "secret123"));

        assertThat(verifiedHashes).hasSize(1);
        assertThat(verifiedHashes.getFirst()).isNotEqualTo("hash-of-secret123");
    }

    @Test
    void rejectsWrongPasswordWithoutSession() {
        UseCase.Output output = useCase.execute(input("12345678Z", "wrong-password"));

        assertThat(output.status()).isEqualTo(401);
        assertThat(sessions.sessions).isEmpty();
    }

    @Test
    void publishesLoginFailedForKnownPersonWithWrongPassword() {
        useCase.execute(input("12345678Z", "wrong-password"));

        assertThat(publisher.events).hasSize(1);
        LoginFailed event = (LoginFailed) publisher.events.getFirst();
        assertThat(event.personId()).isEqualTo("person-1");
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void answersTheSameForUnknownPersonAndWrongPassword() {
        UseCase.Output unknown = useCase.execute(input("99999999R", "secret123"));
        UseCase.Output wrongPassword = useCase.execute(input("12345678Z", "wrong-password"));

        assertThat(unknown.status()).isEqualTo(wrongPassword.status());
        assertThat(body(unknown)).isEqualTo(body(wrongPassword));
    }

    private LoginUseCase createUseCase() {
        Map<String, String> people = Map.of("12345678Z", "person-1", "ana@example.com", "person-1");
        Map<String, String> hashes = Map.of("person-1", "hash-of-secret123");
        return new LoginUseCase(
                identifier -> {
                    lookedUpIdentifiers.add(identifier);
                    return Optional.ofNullable(people.get(identifier));
                },
                personId -> Optional.ofNullable(hashes.get(personId)),
                (password, hash) -> {
                    verifiedHashes.add(hash);
                    return hash.equals("hash-of-" + password);
                },
                () -> "token-1",
                sessions,
                publisher,
                () -> NOW);
    }

    private void assertNothingHappened() {
        assertThat(sessions.sessions).isEmpty();
        assertThat(publisher.events).isEmpty();
        assertThat(lookedUpIdentifiers).isEmpty();
    }

    private static UseCase.Input input(String identifier, String password) {
        Map<String, String> form = new HashMap<>();
        form.put("identifier", identifier);
        form.put("password", password);
        return form::get;
    }

    private static String body(UseCase.Output output) {
        return new com.google.gson.Gson().toJson(output.body());
    }
}
