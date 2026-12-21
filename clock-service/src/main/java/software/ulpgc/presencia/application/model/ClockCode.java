package software.ulpgc.presencia.application.model;

import java.time.Duration;
import java.time.Instant;

public record ClockCode(String code, String personId, String organizationId, Instant expiresAt) {

    public static final Duration LIFETIME = Duration.ofSeconds(60);

    public static ClockCode create(String code, String personId, String organizationId, Instant now) {
        return new ClockCode(code, personId, organizationId, now.plus(LIFETIME));
    }

    public boolean isExpiredAt(Instant moment) {
        return !moment.isBefore(expiresAt);
    }
}
