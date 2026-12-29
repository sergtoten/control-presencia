package software.ulpgc.presencia.ui.login;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.AccountGateway;
import software.ulpgc.presencia.ui.style.Layouts;
import software.ulpgc.presencia.ui.style.RaisedButton;
import software.ulpgc.presencia.ui.style.Theme;
import software.ulpgc.presencia.ui.support.Background;
import software.ulpgc.presencia.ui.support.Notice;

import java.awt.BorderLayout;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.*;

public class LoginPanel extends JPanel {

    private record SignedIn(Session session, List<Organization> organizations) {
    }

    private final AccountGateway accounts;
    private final BiConsumer<Session, List<Organization>> onSignedIn;

    private final JTextField identifier = Theme.input(new JTextField());
    private final JPasswordField password = Theme.input(new JPasswordField());
    private final Notice message = new Notice();
    private final RaisedButton enter = new RaisedButton("Entrar");

    public LoginPanel(AccountGateway accounts, BiConsumer<Session, List<Organization>> onSignedIn) {
        this.accounts = accounts;
        this.onSignedIn = onSignedIn;
        enter.addActionListener(event -> signIn());
        password.addActionListener(event -> enter.doClick());
        setLayout(new BorderLayout());
        add(Layouts.screen(form()));
    }

    public JButton defaultButton() {
        return enter;
    }

    public void reset() {
        password.setText("");
        message.setText(" ");
    }

    private JPanel form() {
        return Layouts.column(
                Theme.title("Control de presencia"),
                Theme.label("Entra para fichar"),
                Theme.label("DNI o correo"), identifier,
                Theme.label("Contraseña"), password,
                message, enter);
    }

    private void signIn() {
        String who = identifier.getText().trim();
        String secret = new String(password.getPassword());
        if (who.isEmpty() || secret.isEmpty()) {
            message.warn("Escribe tu DNI o correo y la contraseña.");
            return;
        }
        requestSession(who, secret);
    }

    private void requestSession(String who, String secret) {
        enter.setEnabled(false);
        message.setText(" ");
        Background.run(() -> {
            Session session = accounts.login(who, secret);
            return new SignedIn(session, accounts.organizationsOf(session));
        }, this::succeed, this::fail);
    }

    private void succeed(SignedIn signedIn) {
        enter.setEnabled(true);
        password.setText("");
        onSignedIn.accept(signedIn.session(), signedIn.organizations());
    }

    private void fail(Throwable error) {
        enter.setEnabled(true);
        message.warn(error);
    }
}
