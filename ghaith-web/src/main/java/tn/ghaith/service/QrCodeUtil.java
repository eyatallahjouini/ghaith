package tn.ghaith.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

/** Genere l'image PNG d'un QR code avec la librairie ZXing. */
public final class QrCodeUtil {

    private QrCodeUtil() { }

    public static byte[] png(String contenu, int taille) {
        try {
            BitMatrix matrice = new QRCodeWriter().encode(contenu, BarcodeFormat.QR_CODE, taille, taille,
                    Map.of(EncodeHintType.MARGIN, 1, EncodeHintType.CHARACTER_SET, "UTF-8"));
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrice, "PNG", sortie);
            return sortie.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Impossible de generer le QR code", e);
        }
    }
}
