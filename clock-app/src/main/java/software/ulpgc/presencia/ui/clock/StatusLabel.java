package software.ulpgc.presencia.ui.clock;

import software.ulpgc.presencia.application.model.Status;
import software.ulpgc.presencia.ui.style.Theme;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

class StatusLabel extends JLabel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Atlantic/Canary"));

    StatusLabel() {
        super(" ", SwingConstants.CENTER);
        setFont(Theme.BOLD.deriveFont(18f));
        setForeground(Theme.GREEN_DARK);
    }

    void show(Status status) {
        setText(status.presentSince()
                .map(since -> "Estás dentro desde las " + TIME.format(since))
                .orElse("Ahora mismo estás fuera"));
    }
}
