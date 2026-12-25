package software.ulpgc.presencia.infrastructure.qr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.qrcode.QRCodeWriter;
import software.ulpgc.presencia.application.ports.QrImages;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Optional;

public class ZxingQrImages implements QrImages {

    @Override
    public BufferedImage generate(String text, int size) {
        try {
            return MatrixToImageWriter.toBufferedImage(new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size));
        } catch (WriterException e) {
            throw new IllegalStateException("Cannot draw the QR", e);
        }
    }

    @Override
    public Optional<String> read(BufferedImage image) {
        try {
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
            return Optional.of(new MultiFormatReader().decode(bitmap, Map.of(DecodeHintType.TRY_HARDER, true)).getText());
        } catch (NotFoundException e) {
            return Optional.empty();
        }
    }
}
