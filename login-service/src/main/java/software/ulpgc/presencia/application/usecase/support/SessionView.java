package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Session;

public record SessionView(String personId) {

    public static SessionView of(Session session) {
        return new SessionView(session.personId());
    }
}
