package software.ulpgc.presencia.ui;

import software.ulpgc.presencia.application.ClockCodes;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.Status;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.application.ports.QrImages;

import javax.swing.*;
import java.awt.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/** Clock in and out with the code, typed or read from a QR. */
class ClockPanel extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Atlantic/Canary"));

    private final ClockGateway clock;
    private final QrImages qr;
    private final List<CameraSource> cameras;
    private final Session session;

    private final JComboBox<Organization> organizations = new JComboBox<>();
    private final JLabel status = Theme.label(" ", Theme.BOLD.deriveFont(18f), Theme.GREEN_DARK);
    private final JTextField code = Theme.input(new JTextField());
    private final JLabel message = Theme.label(" ", Theme.BODY, Theme.DANGER);
    private final RaisedButton in = new RaisedButton("Fichar entrada");
    private final RaisedButton out = new RaisedButton("Fichar salida");

    ClockPanel(ClockGateway clock, QrImages qr, List<CameraSource> cameras, Session session,
               List<Organization> mine, Runnable onShowCode, Runnable onSignOut) {
        this.clock = clock;
        this.qr = qr;
        this.cameras = cameras;
        this.session = session;
        mine.forEach(organizations::addItem);
        organizations.setFont(Theme.BODY.deriveFont(17f));
        organizations.setBackground(Color.WHITE);
        code.setHorizontalAlignment(SwingConstants.CENTER);
        code.setFont(Theme.TITLE);

        RaisedButton scan = RaisedButton.secondary("Leer QR");
        RaisedButton showCode = RaisedButton.secondary("Mostrar código a mi equipo");
        RaisedButton leave = RaisedButton.secondary("Salir");
        in.addActionListener(event -> punchTyped(ClockType.IN));
        out.addActionListener(event -> punchTyped(ClockType.OUT));
        scan.addActionListener(event -> scan());
        showCode.addActionListener(event -> onShowCode.run());
        leave.addActionListener(event -> onSignOut.run());
        organizations.addActionListener(event -> {
            showCode.setVisible(selected().map(Organization::canIssueCodes).orElse(false));
            refresh();
        });
        showCode.setVisible(selected().map(Organization::canIssueCodes).orElse(false));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(in);
        buttons.add(out);

        setLayout(new BorderLayout());
        add(Theme.screen(Theme.column(
                Theme.title("Fichar"), organizations, status,
                Theme.label("Código de 6 números"), code, buttons, message, scan, showCode, leave)));
        if (mine.isEmpty()) message.setText("No perteneces a ninguna organización.");
        refresh();
    }

    Optional<Organization> selected() {
        return Optional.ofNullable((Organization) organizations.getSelectedItem());
    }

    private void refresh() {
        selected().ifPresentOrElse(organization -> Background.run(
                () -> clock.statusOf(session, organization.organizationId()),
                this::show,
                error -> fail(error)), () -> {
            in.setEnabled(false);
            out.setEnabled(false);
        });
    }

    private void show(Status current) {
        status.setText(current.presentSince()
                .map(since -> "Estás dentro desde las " + TIME.format(since))
                .orElse("Ahora mismo estás fuera"));
        in.setEnabled(current.presentSince().isEmpty());
        out.setEnabled(current.presentSince().isPresent());
    }

    private void punchTyped(ClockType type) {
        ClockCodes.parse(code.getText()).ifPresentOrElse(
                value -> punch(type, ClockOrigin.CODE, value),
                () -> warn("El código son 6 números."));
    }

    private void scan() {
        // The QR says which code; the button that is enabled says whether it is an entry or an exit.
        ClockType type = in.isEnabled() ? ClockType.IN : ClockType.OUT;
        ScanDialog.read(SwingUtilities.getWindowAncestor(this), cameras, qr).ifPresent(text ->
                ClockCodes.parse(text).ifPresentOrElse(
                        value -> punch(type, ClockOrigin.QR, value),
                        () -> warn("Ese QR no es un código de fichaje.")));
    }

    private void punch(ClockType type, ClockOrigin origin, String value) {
        selected().ifPresent(organization -> Background.run(() -> {
            clock.punch(session, organization.organizationId(), type, origin, value);
            return type;
        }, done -> {
            code.setText("");
            message.setForeground(Theme.GREEN);
            message.setText(done == ClockType.IN ? "Entrada fichada." : "Salida fichada.");
            refresh();
        }, this::fail));
    }

    private void fail(Throwable error) {
        warn(Messages.of(error));
    }

    private void warn(String text) {
        message.setForeground(Theme.DANGER);
        message.setText(text);
    }
}
