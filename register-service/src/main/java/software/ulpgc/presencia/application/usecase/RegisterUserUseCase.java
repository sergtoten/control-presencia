package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.usecase.support.RegisterEvents;
import software.ulpgc.presencia.application.usecase.support.RegisteredView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.UserStore;
import software.ulpgc.presencia.application.ports.security.PasswordHasher;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.DniReader;
import software.ulpgc.presencia.application.usecase.input.EmailReader;
import software.ulpgc.presencia.application.usecase.input.NameReader;
import software.ulpgc.presencia.application.usecase.input.PasswordReader;

import java.util.Optional;
import java.util.UUID;

public class RegisterUserUseCase implements UseCase {

    private final PasswordHasher passwordHasher;
    private final UserStore userStore;
    private final Clock clock;
    private final EventPublisher publisher;

    public RegisterUserUseCase(PasswordHasher passwordHasher, UserStore userStore, Clock clock, EventPublisher publisher) {
        this.passwordHasher = passwordHasher;
        this.userStore = userStore;
        this.clock = clock;
        this.publisher = publisher;
    }
    @Override
    public Output execute(Input input) {
        Optional<String> name = NameReader.from(input);
        Optional<String> password = PasswordReader.from(input);
        Optional<String> dni = DniReader.from(input);
        Optional<String> email = EmailReader.from(input);
        return validateAndRegister(name, password, dni, email);
    }

    private Output validateAndRegister(Optional<String> name, Optional<String> password, Optional<String> dni, Optional<String> email) {
        return RequiredInput.checkFields(
                        RequiredInput.field("name", name),
                        RequiredInput.field("password", password),
                        RequiredInput.field("dni", dni),
                        RequiredInput.field("email", email))
                .orElseGet(() -> register(toUser(name.get(), dni.get(), email.get()), password.get()));
    }

    private Output register(User user, String password) {
        if (!userStore.save(user, passwordHasher.hash(password))) return UseCaseOutput.error(409, "a user with this dni or email already exists");
        publisher.publish(RegisterEvents.registered(clock.now(), user.id()));
        return UseCaseOutput.body(201, RegisteredView.of(user));
    }

    private User toUser(String name, String dni, String email) {
        return new User(UUID.randomUUID().toString(), dni, name, email, clock.now());
    }
}
