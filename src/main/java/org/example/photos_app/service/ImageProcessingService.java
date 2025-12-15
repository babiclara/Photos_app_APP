package org.example.photos_app.service;

import org.example.photos_app.web.dto.DownloadOptions;
import org.example.photos_app.web.dto.ProcessedImageResult;

import java.nio.file.Path;

public interface ImageProcessingService {

    ProcessedImageResult process(Path originalPath, String originalFilename, DownloadOptions options);
}
