package software.ulpgc.presencia.ui.clock;

import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Status;
import software.ulpgc.presencia.ui.style.RaisedButton;

import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.*;

class PunchButtons extends JPanel {

    private final RaisedButton in = new RaisedButton("Fichar entrada");
    private final RaisedButton out = new RaisedButton("Fichar salida");

    PunchButtons(Consumer<ClockType> onPunch) {
        super(new GridLayout(1, 2, 12, 0));
        setOpaque(false);
        in.addActionListener(event -> onPunch.accept(ClockType.IN));
        out.addActionListener(event -> onPunch.accept(ClockType.OUT));
        add(in);
        add(out);
    }

    void allow(Status status) {
        in.setEnabled(status.presentSince().isEmpty());
        out.setEnabled(status.presentSince().isPresent());
    }

    void block() {
        in.setEnabled(false);
        out.setEnabled(false);
    }

    ClockType nextType() {
        return in.isEnabled() ? ClockType.IN : ClockType.OUT;
    }
}
