package software.ulpgc.presencia.application.model;

import java.time.Instant;

public record Punch(ClockType type, Instant occurredAt) {
}
