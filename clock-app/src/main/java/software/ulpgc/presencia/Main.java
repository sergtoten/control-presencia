package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ports.CameraSource;
import software.ulpgc.presencia.application.ports.QrImages;
import software.ulpgc.presencia.infrastructure.camera.ScreenCamera;
import software.ulpgc.presencia.infrastructure.camera.WebcamCamera;
import software.ulpgc.presencia.infrastructure.http.HttpPresenceApi;
import software.ulpgc.presencia.infrastructure.qr.ZxingQrImages;
import software.ulpgc.presencia.ui.MainFrame;

import javax.swing.*;
import java.util.List;

public class Main {

    static void main(String[] args) {
        QrImages qr = new ZxingQrImages();
        List<CameraSource> cameras = List.of(
                new CameraSource("Pantalla", ScreenCamera::new),
                new CameraSource("Cámara del equipo", window -> new WebcamCamera()));

        if (args.length > 0 && args[0].equals("scan")) {
            ScannerMode.run(cameras, qr);
            return;
        }
        String url = System.getenv().getOrDefault("API_URL", "http://127.0.0.1:8080/api");
        HttpPresenceApi api = new HttpPresenceApi(url);
        SwingUtilities.invokeLater(() -> new MainFrame(api, api, qr, cameras).setVisible(true));
    }
}
