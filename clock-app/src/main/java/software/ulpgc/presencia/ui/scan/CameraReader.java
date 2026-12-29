package software.ulpgc.presencia.ui.scan;

import software.ulpgc.presencia.application.ports.Camera;
import software.ulpgc.presencia.application.ports.QrImages;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.*;

class CameraReader {

    private static final int PAUSE_MILLIS = 200;

    private final QrImages qr;
    private final CameraPreview preview;
    private final Consumer<String> onRead;

    private Thread thread;

    CameraReader(QrImages qr, CameraPreview preview, Consumer<String> onRead) {
        this.qr = qr;
        this.preview = preview;
        this.onRead = onRead;
    }

    void watch(Supplier<Camera> camera) {
        stop();
        preview.showOpening();
        thread = new Thread(() -> capture(camera.get()), "camera");
        thread.setDaemon(true);
        thread.start();
    }

    void stop() {
        if (thread != null) thread.interrupt();
    }

    private void capture(Camera camera) {
        Thread current = Thread.currentThread();
        try (camera) {
            if (camera.open()) readFrames(camera, current);
            else later(current, preview::showUnavailable);
        } catch (InterruptedException e) {
            current.interrupt();
        }
    }

    private void readFrames(Camera camera, Thread current) throws InterruptedException {
        while (!current.isInterrupted()) {
            Optional<BufferedImage> frame = camera.frame();
            if (frame.isEmpty() || found(frame.get(), current)) return;
            Thread.sleep(PAUSE_MILLIS);
        }
    }

    private boolean found(BufferedImage frame, Thread current) {
        Image scaled = CameraPreview.scaled(frame);
        later(current, () -> preview.showFrame(scaled));
        Optional<String> text = qr.read(frame);
        text.ifPresent(value -> later(current, () -> onRead.accept(value)));
        return text.isPresent();
    }

    private void later(Thread source, Runnable action) {
        SwingUtilities.invokeLater(() -> {
            if (source == thread) action.run();
        });
    }
}
