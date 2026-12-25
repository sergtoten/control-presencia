package software.ulpgc.presencia.application.model;

import java.time.Instant;
import java.util.Optional;

public record Status(Optional<Instant> presentSince) {
}
