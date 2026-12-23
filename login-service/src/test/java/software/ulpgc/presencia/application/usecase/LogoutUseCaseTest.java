package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.event.LoggedOut;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class LogoutUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    private InMemorySessionStore sessions;
    private RecordingEventPublisher publisher;
    private LogoutUseCase useCase;

    @BeforeEach
    void setUp() {
        sessions = new InMemorySessionStore();
        publisher = new RecordingEventPublisher();
        useCase = new LogoutUseCase(sessions, publisher, () -> NOW);
        sessions.save(Session.start("token-1", "person-1", NOW));
    }

    @Test
    void deletesTheSessionAndAnswersOk() {
        UseCase.Output output = useCase.execute(token("token-1"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("{\"status\":\"logged out\"}");
        assertThat(sessions.sessions).isEmpty();
    }

    @Test
    void publishesLoggedOutWithThePersonOfTheSession() {
        useCase.execute(token("token-1"));

        assertThat(publisher.events).hasSize(1);
        LoggedOut event = (LoggedOut) publisher.events.getFirst();
        assertThat(event.personId()).isEqualTo("person-1");
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void rejectsMissingToken() {
        UseCase.Output output = useCase.execute(token(null));

        assertThat(output.status()).isEqualTo(401);
        assertThat(sessions.sessions).hasSize(1);
        assertThat(publisher.events).isEmpty();
    }

    @Test
    void rejectsUnknownSessionWithoutEvent() {
        UseCase.Output output = useCase.execute(token("other-token"));

        assertThat(output.status()).isEqualTo(401);
        assertThat(sessions.sessions).hasSize(1);
        assertThat(publisher.events).isEmpty();
    }

    @Test
    void secondLogoutWithTheSameTokenIsRejected() {
        useCase.execute(token("token-1"));

        UseCase.Output second = useCase.execute(token("token-1"));

        assertThat(second.status()).isEqualTo(401);
        assertThat(publisher.events).hasSize(1);
    }

    private static UseCase.Input token(String value) {
        return key -> value;
    }

    private static String body(UseCase.Output output) {
        return new com.google.gson.Gson().toJson(output.body());
    }
}
