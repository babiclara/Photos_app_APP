package org.example.photos_app.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.photos_app.service.StorageService;
import org.example.photos_app.util.ImageUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service // SINGLETON (only one object used in whole project)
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

        BufferedImage original = ImageIO.read(file.getInputStream());
        if (original == null) throw new IllegalArgumentException("Invalid image");

        String targetFormat = ImageUtils.resolveFormat(file, format);
        BufferedImage processed = ImageUtils.resizeImage(original, resizeOption);

        if (!"png".equalsIgnoreCase(targetFormat) && processed.getColorModel().hasAlpha()) {
            BufferedImage rgbImage = new BufferedImage(
                    processed.getWidth(),
                    processed.getHeight(),
                    BufferedImage.TYPE_INT_RGB
            );
            Graphics2D g = rgbImage.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, rgbImage.getWidth(), rgbImage.getHeight());
            g.drawImage(processed, 0, 0, null);
            g.dispose();
            processed = rgbImage;
        }

        String filename = UUID.randomUUID() + "." + targetFormat;
        Path path = uploadDir.resolve(filename);

        ImageIO.write(processed, targetFormat, path.toFile());

        log.info("Saved image as {} with resizeOption={} to {}", targetFormat, resizeOption, path);

        return filename;
    }
}