package software.ulpgc.presencia.application.ports.system;

import java.time.Instant;

public interface Clock {
    Instant now();
}
