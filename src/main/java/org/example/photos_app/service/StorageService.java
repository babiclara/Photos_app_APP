package org.example.photos_app.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface StorageService {

    String saveFile(MultipartFile file, String format, String resizeOption) throws IOException;

}
