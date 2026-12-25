package software.ulpgc.presencia.ui;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.AccountGateway;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.application.ports.QrImages;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final AccountGateway accounts;
    private final ClockGateway clock;
    private final QrImages qr;
    private final List<CameraSource> cameras;
    private final LoginPanel login;

    public MainFrame(AccountGateway accounts, ClockGateway clock, QrImages qr, List<CameraSource> cameras) {
        super("Control de presencia · Fichaje");
        this.accounts = accounts;
        this.clock = clock;
        this.qr = qr;
        this.cameras = cameras;
        this.login = new LoginPanel(accounts, this::showClock);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 760));
        setLocationByPlatform(true);
        show(login);
        getRootPane().setDefaultButton(login.defaultButton());
    }

    private void show(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    private void showClock(Session session, List<Organization> organizations) {
        ClockPanel[] panel = new ClockPanel[1];
        panel[0] = new ClockPanel(clock, qr, cameras, session, organizations,
                () -> panel[0].selected().ifPresent(organization -> showCode(session, organization, panel[0])),
                () -> signOut(session));
        getRootPane().setDefaultButton(null);
        show(panel[0]);
    }

    private void showCode(Session session, Organization organization, JPanel previous) {
        show(new CodePanel(clock, qr, session, organization, () -> show(previous)));
    }

    private void signOut(Session session) {
        Background.run(() -> {
            accounts.logout(session);
            return session;
        }, done -> {
        }, error -> {
        });
        login.reset(" ");
        show(login);
        getRootPane().setDefaultButton(login.defaultButton());
    }
}
