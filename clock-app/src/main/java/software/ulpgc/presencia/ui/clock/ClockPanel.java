package software.ulpgc.presencia.ui.clock;

import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.Status;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.ui.scan.ScanDialog;
import software.ulpgc.presencia.ui.style.Layouts;
import software.ulpgc.presencia.ui.style.RaisedButton;
import software.ulpgc.presencia.ui.style.Theme;
import software.ulpgc.presencia.ui.support.Background;
import software.ulpgc.presencia.ui.support.Notice;

import java.awt.BorderLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

public class ClockPanel extends JPanel {

    private final ClockGateway clock;
    private final Puncher puncher;
    private final QrImages qr;
    private final List<CameraSource> cameras;
    private final Session session;

    private final OrganizationPicker organizations;
    private final StatusLabel status = new StatusLabel();
    private final JTextField code = Theme.input(new JTextField());
    private final PunchButtons buttons = new PunchButtons(this::punchTyped);
    private final Notice message = new Notice();
    private final RaisedButton showCode = RaisedButton.secondary("Mostrar código a mi equipo");

    public ClockPanel(ClockGateway clock, QrImages qr, List<CameraSource> cameras, Session session,
                      List<Organization> mine, Consumer<Organization> onShowCode, Runnable onSignOut) {
        this.clock = clock;
        this.qr = qr;
        this.cameras = cameras;
        this.session = session;
        this.organizations = new OrganizationPicker(mine);
        this.puncher = new Puncher(clock, session, organizations, message, this::punched);
        code.setHorizontalAlignment(SwingConstants.CENTER);
        code.setFont(Theme.TITLE);
        showCode.addActionListener(event -> organizations.selected().ifPresent(onShowCode));
        organizations.addActionListener(event -> organizationChanged());

        setLayout(new BorderLayout());
        add(Layouts.screen(form(onSignOut)));
        if (mine.isEmpty()) message.setText("No perteneces a ninguna organización.");
        organizationChanged();
    }

    private JPanel form(Runnable onSignOut) {
        RaisedButton scan = RaisedButton.secondary("Leer QR");
        RaisedButton leave = RaisedButton.secondary("Salir");
        scan.addActionListener(event -> scan());
        leave.addActionListener(event -> onSignOut.run());
        return Layouts.column(
                Theme.title("Fichar"), organizations, status,
                Theme.label("Código de 6 números"), code, buttons, message, scan, showCode, leave);
    }

    private void organizationChanged() {
        showCode.setVisible(organizations.selected().map(Organization::canIssueCodes).orElse(false));
        refresh();
    }

    private void refresh() {
        organizations.selected().ifPresentOrElse(organization -> Background.run(
                () -> clock.statusOf(session, organization.organizationId()),
                this::showStatus,
                message::warn), buttons::block);
    }

    private void showStatus(Status current) {
        status.show(current);
        buttons.allow(current);
    }

    private void punchTyped(ClockType type) {
        puncher.punchTyped(type, code.getText());
    }

    private void scan() {
        ClockType type = buttons.nextType();
        ScanDialog.read(SwingUtilities.getWindowAncestor(this), cameras, qr)
                .ifPresent(text -> puncher.punchScanned(type, text));
    }

    private void punched() {
        code.setText("");
        refresh();
    }
}
