package software.ulpgc.presencia.ui.support;

import software.ulpgc.presencia.ui.style.Theme;

import javax.swing.*;

public class Notice extends JLabel {

    public Notice() {
        super(" ", SwingConstants.CENTER);
        setFont(Theme.BODY);
        setForeground(Theme.DANGER);
    }

    public void warn(String text) {
        show(text, Theme.DANGER);
    }

    public void warn(Throwable error) {
        warn(Messages.of(error));
    }

    public void confirm(String text) {
        show(text, Theme.GREEN);
    }

    private void show(String text, java.awt.Color color) {
        setForeground(color);
        setText(text);
    }
}
