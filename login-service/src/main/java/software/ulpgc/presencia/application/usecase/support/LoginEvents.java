package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.event.LoggedIn;
import software.ulpgc.presencia.application.model.event.LoggedOut;
import software.ulpgc.presencia.application.model.event.LoginEvent;
import software.ulpgc.presencia.application.model.event.LoginFailed;

import java.time.Instant;
import java.util.UUID;

public final class LoginEvents {

    private LoginEvents() {
    }

    public static LoginEvent loggedIn(Instant now, String personId) {
        return new LoggedIn(newId(), now, personId);
    }

    public static LoginEvent loginFailed(Instant now, String personId) {
        return new LoginFailed(newId(), now, personId);
    }

    public static LoginEvent loggedOut(Instant now, String personId) {
        return new LoggedOut(newId(), now, personId);
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }
}
