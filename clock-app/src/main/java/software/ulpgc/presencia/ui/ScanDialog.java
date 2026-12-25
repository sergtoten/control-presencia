package software.ulpgc.presencia.ui;

import software.ulpgc.presencia.application.ports.Camera;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.QrImages;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;
import javax.swing.Timer;

/** Shows what the chosen camera sees until it finds a QR or the person closes it. */
public final class ScanDialog {

    private static final int WIDTH = 400;
    private static final int HEIGHT = 260;
    private static final int TASKBAR = 48;
    private static final int NOTICE_MILLIS = 1500;

    private final JDialog dialog;
    private final QrImages qr;
    private final JLabel view = Theme.label("Abriendo la cámara…");

    private Thread reader;
    private String found;

    private ScanDialog(Window owner, List<CameraSource> sources, QrImages qr) {
        this.qr = qr;
        this.dialog = new JDialog(owner, "Leer el QR", Dialog.ModalityType.APPLICATION_MODAL);

        JComboBox<CameraSource> choice = new JComboBox<>(sources.toArray(CameraSource[]::new));
        choice.setFont(Theme.BODY);
        choice.addActionListener(event -> watch((CameraSource) choice.getSelectedItem()));

        view.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        view.setOpaque(true);
        view.setBackground(Theme.CREAM);

        dialog.add(choice, BorderLayout.NORTH);
        dialog.add(view, BorderLayout.CENTER);
        dialog.pack();
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                reader.interrupt();
            }
        });
        // Bottom right, so it does not cover the QR the virtual camera has to see.
        Rectangle screen = MouseInfo.getPointerInfo().getDevice().getDefaultConfiguration().getBounds();
        dialog.setLocation(screen.x + screen.width - dialog.getWidth(), screen.y + screen.height - dialog.getHeight() - TASKBAR);
        dialog.setAlwaysOnTop(true);
        watch(sources.getFirst());
    }

    public static Optional<String> read(Window owner, List<CameraSource> sources, QrImages qr) {
        ScanDialog scan = new ScanDialog(owner, sources, qr);
        scan.dialog.setVisible(true);
        return Optional.ofNullable(scan.found);
    }

    private void watch(CameraSource source) {
        if (reader != null) reader.interrupt();
        view.setIcon(null);
        view.setText("Abriendo la cámara…");
        reader = new Thread(() -> capture(source.camera().apply(dialog)), "camera");
        reader.setDaemon(true);
        reader.start();
    }

    // The camera is opened and closed by this thread, so it is always released.
    private void capture(Camera camera) {
        Thread current = Thread.currentThread();
        try (camera) {
            if (!camera.open()) {
                later(current, () -> view.setText("No se puede abrir esta cámara."));
                return;
            }
            while (!current.isInterrupted()) {
                Optional<BufferedImage> frame = camera.frame();
                if (frame.isEmpty()) return;
                Image preview = preview(frame.get());
                later(current, () -> {
                    view.setText("");
                    view.setIcon(new ImageIcon(preview));
                });
                Optional<String> text = qr.read(frame.get());
                if (text.isPresent()) {
                    later(current, () -> finish(text.get()));
                    return;
                }
                Thread.sleep(200);
            }
        } catch (InterruptedException e) {
            current.interrupt();
        }
    }

    // Says what happened before closing, so it does not look as if the window just vanished.
    private void finish(String text) {
        found = text;
        view.setIcon(null);
        view.setText("QR leído");
        view.setFont(Theme.TITLE);
        Timer close = new Timer(NOTICE_MILLIS, event -> dialog.dispose());
        close.setRepeats(false);
        close.start();
    }

    /** Runs on the interface thread, unless this camera has been replaced meanwhile. */
    private void later(Thread source, Runnable action) {
        SwingUtilities.invokeLater(() -> {
            if (source == reader) action.run();
        });
    }

    private static Image preview(BufferedImage frame) {
        double scale = Math.min((double) WIDTH / frame.getWidth(), (double) HEIGHT / frame.getHeight());
        return frame.getScaledInstance((int) (frame.getWidth() * scale), (int) (frame.getHeight() * scale), Image.SCALE_FAST);
    }
}
