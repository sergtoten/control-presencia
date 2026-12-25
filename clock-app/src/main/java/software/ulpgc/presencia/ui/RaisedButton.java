package software.ulpgc.presencia.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** A button that looks raised and sinks when pressed. */
class RaisedButton extends JButton {

    private static final int DEPTH = 5;

    private final Color face;
    private final Color edge;

    RaisedButton(String text) {
        this(text, Theme.GREEN, Theme.GREEN_DARK, Theme.CREAM);
    }

    static RaisedButton secondary(String text) {
        return new RaisedButton(text, Theme.BEIGE, Theme.BEIGE_DARK, Theme.GREEN_DARK);
    }

    private RaisedButton(String text, Color face, Color edge, Color ink) {
        super(text);
        this.face = face;
        this.edge = edge;
        setForeground(ink);
        setFont(Theme.BOLD.deriveFont(16f));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(new EmptyBorder(12, 18, 12 + DEPTH, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int sink = getModel().isPressed() ? DEPTH - 1 : 0;
        g.setColor(isEnabled() ? edge : Theme.BEIGE_DARK);
        g.fillRoundRect(0, DEPTH, getWidth(), getHeight() - DEPTH, 16, 16);
        g.setColor(isEnabled() ? face : Theme.BEIGE);
        g.fillRoundRect(0, sink, getWidth(), getHeight() - DEPTH, 16, 16);
        if (hasFocus()) {
            g.setColor(new Color(0xd9a441));
            g.drawRoundRect(2, sink + 2, getWidth() - 5, getHeight() - DEPTH - 5, 12, 12);
        }
        g.translate(0, sink);
        super.paintComponent(g);
        g.dispose();
    }
}
