package software.ulpgc.presencia.infrastructure.adapters.system;

import software.ulpgc.presencia.application.ports.system.Clock;

import java.time.Instant;

public class SystemClock implements Clock {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
