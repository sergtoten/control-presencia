package software.ulpgc.presencia.ui.support;

import software.ulpgc.presencia.application.ServiceException;

public final class Messages {

    private Messages() {
    }

    public static String of(Throwable error) {
        if (!(error instanceof ServiceException rejected)) return "Algo ha fallado. Inténtalo de nuevo.";
        if (rejected.status() == 0) return "No se puede conectar con el servidor.";
        return switch (rejected.getMessage()) {
            case "invalid identifier or password" -> "El DNI o correo y la contraseña no coinciden.";
            case "Invalid or expired code" -> "El código no vale o ha caducado.";
            case "Already clocked in" -> "Ya habías fichado la entrada.";
            case "Not clocked in" -> "Todavía no has fichado la entrada.";
            case "invalid or expired session", "missing or invalid session" -> "Tu sesión ha caducado. Vuelve a entrar.";
            default -> "No se ha podido completar la operación.";
        };
    }
}
