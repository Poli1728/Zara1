package org.zara.Model;

import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public final class ImageBase64Codec {
    private ImageBase64Codec() {}


    public static String fileToDataUrl(String filePath) {
        try {
            Path p = Path.of(filePath);
            byte[] bytes = Files.readAllBytes(p);

            String mime = Files.probeContentType(p);
            if (mime == null || !mime.startsWith("image/")) {
                mime = guessMimeFromExtension(filePath);
            }

            String b64 = Base64.getEncoder().encodeToString(bytes);
            return "data:" + mime + ";base64," + b64;

        } catch (IOException e) {
            throw new RuntimeException("Errore conversione immagine->base64: " + filePath, e);
        }
    }


    public static Image dataUrlToImage(String stored) {
        if (stored == null || stored.isBlank()) return null;

        String b64 = stored.trim();

        int comma = b64.indexOf(',');
        if (b64.startsWith("data:") && comma >= 0) {
            b64 = b64.substring(comma + 1);
        }

        byte[] bytes = Base64.getDecoder().decode(b64);
        return new Image(new ByteArrayInputStream(bytes));
    }

    private static String guessMimeFromExtension(String filePath) {
        String s = filePath.toLowerCase();
        if (s.endsWith(".png")) return "image/png";
        if (s.endsWith(".jpg") || s.endsWith(".jpeg")) return "image/jpeg";
        if (s.endsWith(".gif")) return "image/gif";
        if (s.endsWith(".webp")) return "image/webp";
        return "image/*";
    }
}