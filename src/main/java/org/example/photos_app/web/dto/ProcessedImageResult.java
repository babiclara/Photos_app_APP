package org.example.photos_app.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedImageResult {
    private byte[] bytes;
    private String outputFilename;
    private String contentType;
    private String outputFormat;
}
