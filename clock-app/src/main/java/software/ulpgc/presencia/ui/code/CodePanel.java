package software.ulpgc.presencia.ui.code;

import software.ulpgc.presencia.application.model.IssuedCode;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.ui.style.Layouts;
import software.ulpgc.presencia.ui.style.RaisedButton;
import software.ulpgc.presencia.ui.style.Theme;
import software.ulpgc.presencia.ui.support.Background;
import software.ulpgc.presencia.ui.support.Messages;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.Duration;
import java.time.Instant;
import javax.swing.*;

public class CodePanel extends JPanel {

    private static final int QR_SIZE = 260;
    private static final String NO_CODE = "··· ···";

    private final ClockGateway clock;
    private final QrImages qr;
    private final Session session;
    private final Organization organization;

    private final JLabel picture = new JLabel("", SwingConstants.CENTER);
    private final JLabel digits = Theme.label(NO_CODE, Theme.TITLE.deriveFont(44f), Theme.GREEN_DARK);
    private final JLabel remaining = Theme.label(" ");
    private final Timer timer = new Timer(1000, event -> tick());

    private Instant expiresAt = Instant.MIN;
    private boolean asking;

    public CodePanel(ClockGateway clock, QrImages qr, Session session, Organization organization, Runnable onBack) {
        this.clock = clock;
        this.qr = qr;
        this.session = session;
        this.organization = organization;
        picture.setPreferredSize(new Dimension(QR_SIZE, QR_SIZE));
        RaisedButton back = RaisedButton.secondary("Volver");
        back.addActionListener(event -> onBack.run());

        setLayout(new BorderLayout());
        add(Layouts.screen(Layouts.column(Theme.title(organization.name()), picture, digits, remaining, back)));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
        tick();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    private void tick() {
        long seconds = Duration.between(Instant.now(), expiresAt).toSeconds();
        if (seconds > 0) remaining.setText("Vale durante " + seconds + " segundos más");
        else renew();
    }

    private void renew() {
        if (asking) return;
        asking = true;
        Background.run(() -> clock.issueCode(session, organization.organizationId()), this::showCode, this::showFailure);
    }

    private void showCode(IssuedCode issued) {
        asking = false;
        expiresAt = issued.expiresAt();
        picture.setIcon(new ImageIcon(qr.generate(issued.code(), QR_SIZE)));
        digits.setText(issued.code().substring(0, 3) + " " + issued.code().substring(3));
        tick();
    }

    private void showFailure(Throwable error) {
        asking = false;
        timer.stop();
        picture.setIcon(null);
        digits.setText(NO_CODE);
        remaining.setText(Messages.of(error));
    }
}
