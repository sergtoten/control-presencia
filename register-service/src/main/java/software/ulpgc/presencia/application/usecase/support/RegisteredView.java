package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.User;

public record RegisteredView(String id) {

    public static RegisteredView of(User user) {
        return new RegisteredView(user.id());
    }
}
