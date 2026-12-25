package software.ulpgc.presencia.application.model;

import java.time.Instant;

public record IssuedCode(String code, Instant expiresAt) {
}
