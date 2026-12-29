package software.ulpgc.presencia.ui.clock;

import software.ulpgc.presencia.application.ClockCodes;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.ui.support.Background;
import software.ulpgc.presencia.ui.support.Notice;

class Puncher {

    private final ClockGateway clock;
    private final Session session;
    private final OrganizationPicker organizations;
    private final Notice message;
    private final Runnable onPunched;

    Puncher(ClockGateway clock, Session session, OrganizationPicker organizations, Notice message, Runnable onPunched) {
        this.clock = clock;
        this.session = session;
        this.organizations = organizations;
        this.message = message;
        this.onPunched = onPunched;
    }

    void punchTyped(ClockType type, String typed) {
        ClockCodes.parse(typed).ifPresentOrElse(
                value -> punch(type, ClockOrigin.CODE, value),
                () -> message.warn("El código son 6 números."));
    }

    void punchScanned(ClockType type, String text) {
        ClockCodes.parse(text).ifPresentOrElse(
                value -> punch(type, ClockOrigin.QR, value),
                () -> message.warn("Ese QR no es un código de fichaje."));
    }

    private void punch(ClockType type, ClockOrigin origin, String value) {
        organizations.selected().ifPresent(organization -> Background.run(() -> {
            clock.punch(session, organization.organizationId(), type, origin, value);
            return type;
        }, this::confirm, message::warn));
    }

    private void confirm(ClockType type) {
        message.confirm(type == ClockType.IN ? "Entrada fichada." : "Salida fichada.");
        onPunched.run();
    }
}
