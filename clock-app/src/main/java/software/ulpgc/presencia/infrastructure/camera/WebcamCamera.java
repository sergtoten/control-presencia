package software.ulpgc.presencia.infrastructure.camera;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamException;
import software.ulpgc.presencia.application.ports.Camera;

import java.awt.image.BufferedImage;
import java.util.Optional;

public class WebcamCamera implements Camera {

    private Webcam webcam;

    @Override
    public boolean open() {
        try {
            webcam = Webcam.getDefault();
            return webcam != null && webcam.open();
        } catch (WebcamException e) {
            return false;
        }
    }

    @Override
    public Optional<BufferedImage> frame() {
        return Optional.ofNullable(webcam).filter(Webcam::isOpen).map(Webcam::getImage);
    }

    @Override
    public void close() {
        if (webcam != null) webcam.close();
    }
}
