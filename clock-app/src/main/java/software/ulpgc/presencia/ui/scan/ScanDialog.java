package software.ulpgc.presencia.ui.scan;

import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.ui.style.Theme;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Optional;
import javax.swing.*;

public final class ScanDialog {

    private static final int TASKBAR = 48;
    private static final int NOTICE_MILLIS = 1500;

    private final JDialog dialog;
    private final CameraPreview preview = new CameraPreview();
    private final CameraReader reader;

    private String found;

    private ScanDialog(Window owner, List<CameraSource> sources, QrImages qr) {
        this.dialog = new JDialog(owner, "Leer el QR", Dialog.ModalityType.APPLICATION_MODAL);
        this.reader = new CameraReader(qr, preview, this::finish);
        dialog.add(cameraChoice(sources), BorderLayout.NORTH);
        dialog.add(preview, BorderLayout.CENTER);
        dialog.pack();
        stopReaderOnClose();
        moveToBottomRight();
        dialog.setAlwaysOnTop(true);
        watch(sources.getFirst());
    }

    public static Optional<String> read(Window owner, List<CameraSource> sources, QrImages qr) {
        ScanDialog scan = new ScanDialog(owner, sources, qr);
        scan.dialog.setVisible(true);
        return Optional.ofNullable(scan.found);
    }

    private JComboBox<CameraSource> cameraChoice(List<CameraSource> sources) {
        JComboBox<CameraSource> choice = new JComboBox<>(sources.toArray(CameraSource[]::new));
        choice.setFont(Theme.BODY);
        choice.addActionListener(event -> watch((CameraSource) choice.getSelectedItem()));
        return choice;
    }

    private void stopReaderOnClose() {
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                reader.stop();
            }
        });
    }

    private void moveToBottomRight() {
        Rectangle screen = MouseInfo.getPointerInfo().getDevice().getDefaultConfiguration().getBounds();
        dialog.setLocation(screen.x + screen.width - dialog.getWidth(), screen.y + screen.height - dialog.getHeight() - TASKBAR);
    }

    private void watch(CameraSource source) {
        reader.watch(() -> source.camera().apply(dialog));
    }

    private void finish(String text) {
        found = text;
        preview.showRead();
        Timer close = new Timer(NOTICE_MILLIS, event -> dialog.dispose());
        close.setRepeats(false);
        close.start();
    }
}
