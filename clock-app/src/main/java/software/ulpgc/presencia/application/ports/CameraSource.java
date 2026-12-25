package software.ulpgc.presencia.application.ports;

import java.awt.Window;
import java.util.function.Function;

/** A camera the person can choose, by name. It receives the window that is going to show what it sees. */
public record CameraSource(String name, Function<Window, Camera> camera) {

    @Override
    public String toString() {
        return name;
    }
}
