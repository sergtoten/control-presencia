package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.event.RegisterEvent;
import software.ulpgc.presencia.application.model.event.UserRegistered;

import java.time.Instant;
import java.util.UUID;

public final class RegisterEvents {

    private RegisterEvents() {
    }

    public static RegisterEvent registered(Instant now, String personId) {
        return new UserRegistered(UUID.randomUUID().toString(), now, personId);
    }
}
