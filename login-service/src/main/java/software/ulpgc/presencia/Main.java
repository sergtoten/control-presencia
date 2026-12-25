package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.CredentialStore;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.usecase.LoginUseCase;
import software.ulpgc.presencia.application.usecase.LogoutUseCase;
import software.ulpgc.presencia.application.usecase.VerifySessionUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinBearerInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinFormInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinSessionHeaders;
import software.ulpgc.presencia.infrastructure.adapters.security.BCryptPasswordVerifier;
import software.ulpgc.presencia.infrastructure.adapters.security.SecureRandomTokenGenerator;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;

import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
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
        UserDirectory directory = Assembly.userDirectory(settings);
        CredentialStore credentials = Assembly.credentialStore(settings);
        SessionStore sessions = Assembly.sessionStore(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        SystemClock clock = new SystemClock();

        UseCase login = new LoginUseCase(directory, credentials, new BCryptPasswordVerifier(),
                new SecureRandomTokenGenerator(), sessions, events, clock);
        UseCase logout = new LogoutUseCase(sessions, events, clock);
        UseCase verify = new VerifySessionUseCase(sessions, clock);

        JavalinOutput output = Assembly.javalinOutput();

        routes(config, login, logout, verify, output);
    }

    static void routes(JavalinConfig config, UseCase login, UseCase logout, UseCase verify, JavalinOutput output) {
        config.routes.post("/login", c -> execute(c, login, new JavalinFormInput(c), output));
        config.routes.post("/logout", c -> execute(c, logout, new JavalinBearerInput(c), output));
        config.routes.get("/session", c -> verifySession(c, verify, output));
    }

    private static void verifySession(Context context, UseCase verify, JavalinOutput output) {
        UseCase.Output result = execute(context, verify, new JavalinBearerInput(context), output);
        if (result.status() == 200) JavalinSessionHeaders.add(context, result.body());
    }

    private static UseCase.Output execute(Context context, UseCase operation, UseCase.Input input, JavalinOutput output) {
        UseCase.Output result = operation.execute(input);
        output.write(context, result);
        return result;
    }
}
