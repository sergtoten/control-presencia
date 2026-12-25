package software.ulpgc.presencia.infrastructure.camera;

import software.ulpgc.presencia.application.ports.Camera;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Optional;

/** Virtual camera: it looks at the screen where its window is, so moving the window changes what it sees. */
public class ScreenCamera implements Camera {

    private final Window window;
    private Robot robot;

    public ScreenCamera(Window window) {
        this.window = window;
    }

    @Override
    public boolean open() {
        try {
            robot = new Robot();
            return true;
        } catch (AWTException e) {
            return false;
        }
    }

    @Override
    public Optional<BufferedImage> frame() {
        return Optional.ofNullable(robot)
                .map(screen -> screen.createScreenCapture(window.getGraphicsConfiguration().getBounds()));
    }

    @Override
    public void close() {
        robot = null;
    }
}
