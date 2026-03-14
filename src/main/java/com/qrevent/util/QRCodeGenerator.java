package com.qrevent.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class QRCodeGenerator {

    private static final Logger log =
            LoggerFactory.getLogger(QRCodeGenerator.class);

    @Value("${app.qr.width:300}")
    private int width;

    @Value("${app.qr.height:300}")
    private int height;

    @Value("${app.qr.base-url:http://localhost:8080/api/checkin/verify}")
    private String baseUrl;

    /**
     * Generates a unique token for a registration
     */
    public String generateQrToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Generates a QR code image as a Base64-encoded string
     */
    public String generateQrCodeBase64(String token) {
        try {

            String content = baseUrl + "?token=" + token;

            byte[] qrBytes = generateQrCodeBytes(content);

            String base64 = Base64.getEncoder().encodeToString(qrBytes);

            return "data:image/png;base64," + base64;

        } catch (WriterException | IOException e) {

            log.error("Error generating QR code for token: {}", token, e);

            throw new RuntimeException("Failed to generate QR code", e);
        }
    }

    /**
     * Generates QR code bytes (PNG format)
     */
    private byte[] generateQrCodeBytes(String content)
            throws WriterException, IOException {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        Map<EncodeHintType, Object> hints = new HashMap<>();

        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix bitMatrix = qrCodeWriter.encode(
                content,
                BarcodeFormat.QR_CODE,
                width,
                height,
                hints
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        MatrixToImageWriter.writeToStream(
                bitMatrix,
                "PNG",
                outputStream
        );

        return outputStream.toByteArray();
    }
}