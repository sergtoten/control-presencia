package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.SessionView;
import software.ulpgc.presencia.application.usecase.input.TokenReader;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.util.Optional;

public class VerifySessionUseCase implements UseCase {

    private final SessionStore sessionStore;
    private final Clock clock;

    public VerifySessionUseCase(SessionStore sessionStore, Clock clock) {
        this.sessionStore = sessionStore;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> token = TokenReader.from(input);
        return validateAndVerify(token);
    }

    private Output validateAndVerify(Optional<String> token) {
        return RequiredInput.check(token)
                .orElseGet(() -> verify(token.get()));
    }

    private Output verify(String token) {
        Optional<Session> found = sessionStore.find(token);
        if (found.isEmpty()) return invalid();
        Session session = found.get();
        if (session.isExpired(clock.now())) return deleteAndRespond(token);
        return UseCaseOutput.body(200, SessionView.of(session));
    }

    private Output deleteAndRespond(String token) {
        sessionStore.delete(token);
        return invalid();
    }

    private static Output invalid() {
        return UseCaseOutput.error(401, "invalid or expired session");
    }
}
