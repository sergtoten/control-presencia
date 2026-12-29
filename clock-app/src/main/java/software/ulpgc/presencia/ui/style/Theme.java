package software.ulpgc.presencia.ui.style;


import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class Theme {

    public static final Color BEIGE = new Color(0xf3ecdd);
    public static final Color BEIGE_DARK = new Color(0xcfc1a2);
    public static final Color CREAM = new Color(0xfdfaf2);
    public static final Color GREEN = new Color(0x3f6b4f);
    public static final Color GREEN_DARK = new Color(0x27452f);
    public static final Color TEXT = new Color(0x2b3327);
    public static final Color DANGER = new Color(0x9c3b2e);

    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font BOLD = BODY.deriveFont(Font.BOLD);
    public static final Font TITLE = BODY.deriveFont(Font.BOLD, 26f);

    private Theme() {
    }

    public static JLabel title(String text) {
        return label(text, TITLE, GREEN_DARK);
    }

    public static JLabel label(String text) {
        return label(text, BODY, TEXT);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static <T extends JComponent> T input(T component) {
        component.setFont(BODY.deriveFont(17f));
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEIGE_DARK, 2, true), new EmptyBorder(8, 10, 8, 10)));
        component.setBackground(Color.WHITE);
        return component;
    }
}
