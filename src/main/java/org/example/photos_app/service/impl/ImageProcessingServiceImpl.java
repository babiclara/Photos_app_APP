package org.example.photos_app.service.impl;

import org.apache.commons.imaging.ImageFormats;
import org.apache.commons.imaging.Imaging;
import org.example.photos_app.service.ImageProcessingService;
import org.example.photos_app.web.dto.DownloadOptions;
import org.example.photos_app.web.dto.ProcessedImageResult;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;

@Service
public class ImageProcessingServiceImpl implements ImageProcessingService {

    @Override
    public ProcessedImageResult process(Path originalPath, String originalFilename, DownloadOptions options) {
        try {
            BufferedImage img = ImageIO.read(originalPath.toFile());
            if (img == null) {
                throw new IllegalArgumentException("Invalid image (cannot read): " + originalPath);
            }

            img = applyResize(img, options.getResizeOption());

            if (options.isSepia()) {
                img = applySepia(img);
            }
            if (options.isBlur()) {
                img = applyBlur(img, options.getBlurStrength());
            }

            String outFormat = resolveOutputFormat(options.getFormat(), originalFilename);
            String contentType = resolveContentType(outFormat);

            byte[] bytes = toBytes(img, outFormat);

            String baseName = stripExtension(originalFilename != null ? originalFilename : "photo");
            String outputFilename = baseName + "-edited." + outFormat;

            return ProcessedImageResult.builder()
                    .bytes(bytes)
                    .outputFilename(outputFilename)
                    .contentType(contentType)
                    .outputFormat(outFormat)
                    .build();

        } catch (Exception e) {
            throw new IllegalStateException("Failed to process image: " + e.getMessage(), e);
        }
    }

    private BufferedImage applyResize(BufferedImage img, String resizeOption) {
        int targetMaxWidth;

        if ("SMALL".equalsIgnoreCase(resizeOption)) {
            targetMaxWidth = 800;
        } else if ("MEDIUM".equalsIgnoreCase(resizeOption)) {
            targetMaxWidth = 1280;
        } else {
            return img;
        }

        if (img.getWidth() <= targetMaxWidth) {
            return img;
        }

        double scale = (double) targetMaxWidth / (double) img.getWidth();
        int newW = targetMaxWidth;
        int newH = (int) Math.round(img.getHeight() * scale);

        BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(img, 0, 0, newW, newH, null);
        g.dispose();

        return resized;
    }

    private BufferedImage applySepia(BufferedImage img) {
        BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);

                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                int tr = (int) (0.393 * r + 0.769 * g + 0.189 * b);
                int tg = (int) (0.349 * r + 0.686 * g + 0.168 * b);
                int tb = (int) (0.272 * r + 0.534 * g + 0.131 * b);

                tr = Math.min(255, tr);
                tg = Math.min(255, tg);
                tb = Math.min(255, tb);

                int nrgb = (tr << 16) | (tg << 8) | tb;
                out.setRGB(x, y, nrgb);
            }
        }
        return out;
    }

    private BufferedImage applyBlur(BufferedImage img, String strength) {
        img = toConvolveCompatible(img);   // <-- add this line

        int size;
        if ("HIGH".equalsIgnoreCase(strength)) size = 15;
        else if ("LOW".equalsIgnoreCase(strength)) size = 5;
        else size = 9;

        float[] data = new float[size * size];
        float v = 1.0f / (size * size);
        for (int i = 0; i < data.length; i++) data[i] = v;

        Kernel kernel = new Kernel(size, size, data);
        ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);

        BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        op.filter(img, out);
        return out;
    }

    private String resolveOutputFormat(String requested, String originalFilename) {
        if (requested == null || requested.isBlank() || "ORIGINAL".equalsIgnoreCase(requested)) {
            String ext = getExtension(originalFilename);
            if (ext == null) return "jpg";

            ext = ext.toLowerCase();
            if ("jpeg".equals(ext)) return "jpg";
            if ("jpg".equals(ext) || "png".equals(ext) || "bmp".equals(ext)) return ext;

            return "jpg";
        }

        if ("JPG".equalsIgnoreCase(requested) || "JPEG".equalsIgnoreCase(requested)) return "jpg";
        if ("PNG".equalsIgnoreCase(requested)) return "png";
        if ("BMP".equalsIgnoreCase(requested)) return "bmp";

        return "jpg";
    }

    private String resolveContentType(String outFormat) {
        return switch (outFormat.toLowerCase()) {
            case "png" -> "image/png";
            case "bmp" -> "image/bmp";
            default -> "image/jpeg";
        };
    }

    private byte[] toBytes(BufferedImage img, String format) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            if ("bmp".equalsIgnoreCase(format)) {
                if (img.getType() != BufferedImage.TYPE_INT_RGB) {
                    BufferedImage rgb = new BufferedImage(
                            img.getWidth(),
                            img.getHeight(),
                            BufferedImage.TYPE_INT_RGB
                    );
                    Graphics2D g = rgb.createGraphics();
                    g.drawImage(img, 0, 0, null);
                    g.dispose();
                    img = rgb;
                }
                Imaging.writeImage(img, baos, ImageFormats.BMP);
            } else {
                boolean ok = ImageIO.write(img, format, baos);
                if (!ok) {
                    throw new IllegalStateException("No ImageIO writer for format: " + format);
                }
            }
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to process image: " + e.getMessage(), e);
        }
    }


    private String getExtension(String filename) {
        if (filename == null) return null;
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) return null;
        return filename.substring(dot + 1);
    }

    private String stripExtension(String filename) {
        if (filename == null) return "photo";
        int dot = filename.lastIndexOf('.');
        if (dot < 0) return filename;
        return filename.substring(0, dot);
    }

    private BufferedImage toConvolveCompatible(BufferedImage src) {
        if (src == null) return null;

        if (src.getType() == BufferedImage.TYPE_INT_ARGB || src.getType() == BufferedImage.TYPE_INT_RGB) {
            return src;
        }

        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return copy;
    }

}
