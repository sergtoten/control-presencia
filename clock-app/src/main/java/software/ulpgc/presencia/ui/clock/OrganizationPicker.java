package software.ulpgc.presencia.ui.clock;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.ui.style.Theme;

import java.awt.Color;
import java.util.List;
import java.util.Optional;
import javax.swing.*;

class OrganizationPicker extends JComboBox<Organization> {

    OrganizationPicker(List<Organization> organizations) {
        organizations.forEach(this::addItem);
        setFont(Theme.BODY.deriveFont(17f));
        setBackground(Color.WHITE);
    }

    Optional<Organization> selected() {
        return Optional.ofNullable((Organization) getSelectedItem());
    }
}
