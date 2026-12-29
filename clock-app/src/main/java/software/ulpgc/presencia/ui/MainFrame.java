package software.ulpgc.presencia.ui;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.AccountGateway;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.ui.clock.ClockPanel;
import software.ulpgc.presencia.ui.code.CodePanel;
import software.ulpgc.presencia.ui.login.LoginPanel;
import software.ulpgc.presencia.ui.support.Background;

import java.awt.Container;
import java.awt.Dimension;
import java.util.List;
import javax.swing.*;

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
        showLogin();
    }

    private void show(Container panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    private void showLogin() {
        show(login);
        getRootPane().setDefaultButton(login.defaultButton());
    }

    private void showClock(Session session, List<Organization> organizations) {
        ClockPanel panel = new ClockPanel(clock, qr, cameras, session, organizations,
                organization -> showCode(session, organization),
                () -> signOut(session));
        getRootPane().setDefaultButton(null);
        show(panel);
    }

    private void showCode(Session session, Organization organization) {
        Container previous = getContentPane();
        show(new CodePanel(clock, qr, session, organization, () -> show(previous)));
    }

    private void signOut(Session session) {
        logoutInBackground(session);
        login.reset();
        showLogin();
    }

    private void logoutInBackground(Session session) {
        Background.run(() -> {
            accounts.logout(session);
            return session;
        }, done -> {
        }, error -> {
        });
    }
}