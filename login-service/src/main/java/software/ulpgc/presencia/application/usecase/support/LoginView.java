package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Session;

public record LoginView(String token, String personId) {

    public static LoginView of(Session session) {
        return new LoginView(session.token(), session.personId());
    }
}
