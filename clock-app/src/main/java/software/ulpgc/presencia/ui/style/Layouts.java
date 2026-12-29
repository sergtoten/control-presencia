package software.ulpgc.presencia.ui.style;


import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class Layouts {

    private Layouts() {
    }

    public static JPanel column(Component... components) {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);
        GridBagConstraints row = fullWidthRow();
        for (Component component : components) column.add(component, row);
        return column;
    }

    public static JPanel screen(Component content) {
        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBackground(Theme.BEIGE);
        screen.add(card(content));
        return screen;
    }

    private static GridBagConstraints fullWidthRow() {
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(6, 0, 6, 0);
        return row;
    }

    private static JPanel card(Component content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.CREAM);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 6, 0, Theme.BEIGE_DARK), new EmptyBorder(24, 32, 24, 32)));
        card.add(content);
        card.setPreferredSize(new Dimension(420, card.getPreferredSize().height));
        return card;
    }
}
