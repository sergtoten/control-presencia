package software.ulpgc.presencia.application.model;

import java.time.Instant;

public record User(String id, String dni, String name, String email, Instant createdAt) {
}
