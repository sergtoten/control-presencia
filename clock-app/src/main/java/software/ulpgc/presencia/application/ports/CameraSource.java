package software.ulpgc.presencia.application.ports;

import java.awt.Window;
import java.util.function.Function;

public record CameraSource(String name, Function<Window, Camera> camera) {

    @Override
    public String toString() {
        return name;
    }
}
