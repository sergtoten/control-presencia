package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class VerifySessionUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    private InMemorySessionStore sessions;
    private AtomicReference<Instant> now;
    private VerifySessionUseCase useCase;

    @BeforeEach
    void setUp() {
        sessions = new InMemorySessionStore();
        now = new AtomicReference<>(NOW);
        useCase = new VerifySessionUseCase(sessions, now::get);
        sessions.save(Session.start("token-1", "person-1", NOW));
    }

    @Test
    void validSessionReturnsThePersonId() {
        UseCase.Output output = useCase.execute(token("token-1"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("{\"personId\":\"person-1\"}");
    }

    @Test
    void rejectsMissingToken() {
        UseCase.Output output = useCase.execute(token(null));

        assertThat(output.status()).isEqualTo(401);
    }

    @Test
    void rejectsUnknownToken() {
        UseCase.Output output = useCase.execute(token("other-token"));

        assertThat(output.status()).isEqualTo(401);
    }

    @Test
    void rejectsExpiredSessionAndDeletesIt() {
        now.set(NOW.plus(Duration.ofHours(24)));

        UseCase.Output output = useCase.execute(token("token-1"));

        assertThat(output.status()).isEqualTo(401);
        assertThat(sessions.sessions).isEmpty();
    }

    @Test
    void sessionStillValidJustBeforeExpiration() {
        now.set(NOW.plus(Duration.ofHours(24)).minusSeconds(1));

        assertThat(useCase.execute(token("token-1")).status()).isEqualTo(200);
    }

    private static UseCase.Input token(String value) {
        return key -> value;
    }

    private static String body(UseCase.Output output) {
        return new com.google.gson.Gson().toJson(output.body());
    }
}
