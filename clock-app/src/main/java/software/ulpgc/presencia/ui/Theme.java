package software.ulpgc.presencia.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Same greens and beiges as the web. */
final class Theme {

    static final Color BEIGE = new Color(0xf3ecdd);
    static final Color BEIGE_DARK = new Color(0xcfc1a2);
    static final Color CREAM = new Color(0xfdfaf2);
    static final Color GREEN = new Color(0x3f6b4f);
    static final Color GREEN_DARK = new Color(0x27452f);
    static final Color TEXT = new Color(0x2b3327);
    static final Color DANGER = new Color(0x9c3b2e);

    static final Font BODY = new Font("Segoe UI", Font.PLAIN, 15);
    static final Font BOLD = BODY.deriveFont(Font.BOLD);
    static final Font TITLE = BODY.deriveFont(Font.BOLD, 26f);

    private Theme() {
    }

    static JLabel title(String text) {
        return label(text, TITLE, GREEN_DARK);
    }

    static JLabel label(String text) {
        return label(text, BODY, TEXT);
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static <T extends JComponent> T input(T component) {
        component.setFont(BODY.deriveFont(17f));
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BEIGE_DARK, 2, true), new EmptyBorder(8, 10, 8, 10)));
        component.setBackground(Color.WHITE);
        return component;
    }

    /** A vertical column of full width components. */
    static JPanel column(Component... components) {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(6, 0, 6, 0);
        for (Component component : components) column.add(component, row);
        return column;
    }

    static JPanel screen(Component content) {
        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBackground(BEIGE);
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CREAM);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 6, 0, BEIGE_DARK), new EmptyBorder(24, 32, 24, 32)));
        card.add(content);
        card.setPreferredSize(new Dimension(420, card.getPreferredSize().height));
        screen.add(card);
        return screen;
    }
}
