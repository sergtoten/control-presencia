package software.ulpgc.presencia.application.ports;

import java.awt.image.BufferedImage;
import java.util.Optional;

public interface QrImages {

    BufferedImage generate(String text, int size);

    Optional<String> read(BufferedImage image);
}
