package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.usecase.support.LoginEvents;
import software.ulpgc.presencia.application.usecase.support.LogoutView;
import software.ulpgc.presencia.application.usecase.input.TokenReader;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.util.Optional;

public class LogoutUseCase implements UseCase {

    private final SessionStore sessionStore;
    private final EventPublisher publisher;
    private final Clock clock;

    public LogoutUseCase(SessionStore sessionStore, EventPublisher publisher, Clock clock) {
        this.sessionStore = sessionStore;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> token = TokenReader.from(input);
        return validateAndLogout(token);
    }

    private Output validateAndLogout(Optional<String> token) {
        return RequiredInput.check(token)
                .orElseGet(() -> logout(token.get()));
    }

    private Output logout(String token) {
        Optional<Session> session = sessionStore.find(token);
        if (session.isEmpty()) return UseCaseOutput.error(401, "invalid or expired session");
        return deleteAndRespond(session.get());
    }

    private Output deleteAndRespond(Session session) {
        sessionStore.delete(session.token());
        publisher.publish(LoginEvents.loggedOut(clock.now(), session.personId()));
        return UseCaseOutput.body(200, new LogoutView("logged out"));
    }
}
