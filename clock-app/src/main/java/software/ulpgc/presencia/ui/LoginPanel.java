package software.ulpgc.presencia.ui;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.AccountGateway;

import javax.swing.*;
import java.util.List;
import java.util.function.BiConsumer;

class LoginPanel extends JPanel {

    private record SignedIn(Session session, List<Organization> organizations) {
    }

    private final JTextField identifier = Theme.input(new JTextField());
    private final JPasswordField password = Theme.input(new JPasswordField());
    private final JLabel message = Theme.label(" ", Theme.BODY, Theme.DANGER);
    private final RaisedButton enter = new RaisedButton("Entrar");

    LoginPanel(AccountGateway accounts, BiConsumer<Session, List<Organization>> onSignedIn) {
        enter.addActionListener(event -> signIn(accounts, onSignedIn));
        password.addActionListener(event -> enter.doClick());
        setLayout(new java.awt.BorderLayout());
        add(Theme.screen(Theme.column(
                Theme.title("Control de presencia"),
                Theme.label("Entra para fichar"),
                Theme.label("DNI o correo"), identifier,
                Theme.label("Contraseña"), password,
                message, enter)));
    }

    JButton defaultButton() {
        return enter;
    }

    void reset(String notice) {
        password.setText("");
        message.setText(notice);
    }

    private void signIn(AccountGateway accounts, BiConsumer<Session, List<Organization>> onSignedIn) {
        String who = identifier.getText().trim();
        String secret = new String(password.getPassword());
        if (who.isEmpty() || secret.isEmpty()) {
            message.setText("Escribe tu DNI o correo y la contraseña.");
            return;
        }
        enter.setEnabled(false);
        message.setText(" ");
        Background.run(() -> {
            Session session = accounts.login(who, secret);
            return new SignedIn(session, accounts.organizationsOf(session));
        }, signedIn -> {
            enter.setEnabled(true);
            password.setText("");
            onSignedIn.accept(signedIn.session(), signedIn.organizations());
        }, error -> {
            enter.setEnabled(true);
            message.setText(Messages.of(error));
        });
    }
}
