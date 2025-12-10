package org.example.photos_app.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public final class ImageUtils {

    private ImageUtils() {}

    public static String resolveFormat(MultipartFile file, String format) {
        return switch (format.toUpperCase()) {
            case "JPG" -> "jpg";
            case "PNG" -> "png";
            case "BMP" -> "bmp";
            case "ORIGINAL" -> {
                String name = file.getOriginalFilename();
                String ext = name.substring(name.lastIndexOf('.') + 1);
                yield ext.toLowerCase();
            }
            default -> "jpg";
        };
    }

    public static BufferedImage resizeImage(BufferedImage original, String option) {
        return switch (option.toUpperCase()) {
            case "SMALL" -> resize(original, 800);
            case "MEDIUM" -> resize(original, 1280);
            default -> original;
        };
    }

    private static BufferedImage resize(BufferedImage img, int maxWidth) {
        if (img.getWidth() <= maxWidth) return img;

        double scale = maxWidth / (double) img.getWidth();
        int w = maxWidth;
        int h = (int) (img.getHeight() * scale);

        BufferedImage output = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = output.createGraphics();
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        return output;
    }
}
