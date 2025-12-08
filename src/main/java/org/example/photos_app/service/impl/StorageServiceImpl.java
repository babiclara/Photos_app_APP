package org.example.photos_app.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.photos_app.service.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class StorageServiceImpl implements StorageService {

    private final Path uploadDir = Paths.get("uploads");

    public StorageServiceImpl() {
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory", e);
        }
    }

    @Override
    public String saveFile(MultipartFile file, String format, String resizeOption) throws IOException {

        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new IllegalArgumentException("Uploaded file is not a valid image.");
        }

        String targetFormat;
        if ("JPG".equalsIgnoreCase(format)) {
            targetFormat = "jpg";
        } else if ("PNG".equalsIgnoreCase(format)) {
            targetFormat = "png";
        } else if ("BMP".equalsIgnoreCase(format)) {
            targetFormat = "bmp";
        }
        else {
                String originalName = file.getOriginalFilename();
                targetFormat = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
            }

        BufferedImage processed = image;
        if ("MEDIUM".equalsIgnoreCase(resizeOption)) {
            processed = resizeKeepingAspect(image, 1280);
        } else if ("SMALL".equalsIgnoreCase(resizeOption)) {
            processed = resizeKeepingAspect(image, 800);
        }

        String baseName = UUID.randomUUID().toString();
        String storedFilename = baseName + "." + targetFormat;

        Path destination = uploadDir.resolve(storedFilename);

        ImageIO.write(processed, targetFormat, destination.toFile());

        return storedFilename;
    }

    private BufferedImage resizeKeepingAspect(BufferedImage original, int targetMaxWidth) {
        int width = original.getWidth();
        int height = original.getHeight();

        if (width <= targetMaxWidth) {
            return original;
        }

        double scale = (double) targetMaxWidth / width;
        int newWidth = targetMaxWidth;
        int newHeight = (int) (height * scale);

        BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = resized.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2.dispose();

        return resized;
    }
}