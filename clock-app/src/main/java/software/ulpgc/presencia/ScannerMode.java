package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ClockCodes;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.infrastructure.local.CodeRelay;
import software.ulpgc.presencia.ui.ScanDialog;

import javax.swing.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/** Opened by the web: read one QR, hand the code back to the page and exit. No login here. */
final class ScannerMode {

    private static final long WAIT_SECONDS = 30;

    private ScannerMode() {
    }

    static void run(List<CameraSource> cameras, QrImages qr) {
        try (CodeRelay relay = new CodeRelay()) {
            AtomicReference<Optional<String>> read = new AtomicReference<>(Optional.empty());
            SwingUtilities.invokeAndWait(() -> read.set(ScanDialog.read(null, cameras, qr)));
            Optional<String> code = read.get().flatMap(ClockCodes::parse);
            if (code.isPresent()) {
                relay.publish(code.get());
                relay.awaitDelivery(WAIT_SECONDS);
            }
        } catch (IOException e) {
            // The port is taken: another reader window is already open.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("The reader window failed", e.getCause());
        }
        System.exit(0);
    }
}
