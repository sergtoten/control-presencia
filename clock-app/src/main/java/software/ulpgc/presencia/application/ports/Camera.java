package software.ulpgc.presencia.application.ports;

import java.awt.image.BufferedImage;
import java.util.Optional;

public interface Camera extends AutoCloseable {

    boolean open();

    Optional<BufferedImage> frame();

    @Override
    void close();
}
