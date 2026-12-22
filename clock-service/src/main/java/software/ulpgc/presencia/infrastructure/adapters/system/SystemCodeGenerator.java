package software.ulpgc.presencia.infrastructure.adapters.system;

import software.ulpgc.presencia.application.ports.system.CodeGenerator;

import java.security.SecureRandom;

public class SystemCodeGenerator implements CodeGenerator {
    private static final int LENGTH = 6;
    private final SecureRandom random = new SecureRandom();

    @Override
    public String generateCode() {
        return String.format("%0" + LENGTH + "d", random.nextInt(1_000_000));
    }
}
