package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ClockCodes;
import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.infrastructure.local.CodeRelay;
import software.ulpgc.presencia.ui.scan.ScanDialog;

import javax.swing.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

final class ScannerMode {

    private static final long WAIT_SECONDS = 30;

    private ScannerMode() {
    }

    static void run(List<CameraSource> cameras, QrImages qr) {
        try (CodeRelay relay = new CodeRelay()) {
            readAndDeliver(relay, cameras, qr);
        } catch (IOException e) {
            warnReaderUnavailable();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("The reader window failed", e.getCause());
        }
        System.exit(0);
    }

    private static void warnReaderUnavailable() {
        JOptionPane.showMessageDialog(null, "No se puede abrir el lector. Comprueba que no haya otro abierto.",
                "Leer el QR", JOptionPane.WARNING_MESSAGE);
    }

    private static void readAndDeliver(CodeRelay relay, List<CameraSource> cameras, QrImages qr)
            throws InterruptedException, InvocationTargetException {
        AtomicReference<Optional<String>> read = new AtomicReference<>(Optional.empty());
        SwingUtilities.invokeAndWait(() -> read.set(ScanDialog.read(null, cameras, qr)));
        Optional<String> code = read.get().flatMap(ClockCodes::parse);
        if (code.isPresent()) {
            relay.publish(code.get());
            relay.awaitDelivery(WAIT_SECONDS);
        }
    }
}
