package software.ulpgc.presencia.ui.scan;

import software.ulpgc.presencia.ui.style.Theme;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.*;

class CameraPreview extends JLabel {

    private static final int WIDTH = 400;
    private static final int HEIGHT = 260;

    CameraPreview() {
        super("", SwingConstants.CENTER);
        setFont(Theme.BODY);
        setForeground(Theme.TEXT);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setOpaque(true);
        setBackground(Theme.CREAM);
        showOpening();
    }

    static Image scaled(BufferedImage frame) {
        double scale = Math.min((double) WIDTH / frame.getWidth(), (double) HEIGHT / frame.getHeight());
        return frame.getScaledInstance((int) (frame.getWidth() * scale), (int) (frame.getHeight() * scale), Image.SCALE_FAST);
    }

    void showOpening() {
        setIcon(null);
        setText("Abriendo la cámara…");
    }

    void showUnavailable() {
        setText("No se puede abrir esta cámara.");
    }

    void showFrame(Image frame) {
        setText("");
        setIcon(new ImageIcon(frame));
    }

    void showRead() {
        setIcon(null);
        setText("QR leído");
        setFont(Theme.TITLE);
    }
}
