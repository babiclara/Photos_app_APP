package org.example.photos_app.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DownloadOptions {

    @Builder.Default
    private String format = "ORIGINAL";

    @Builder.Default
    private String resizeOption = "ORIGINAL";

    @Builder.Default
    private boolean sepia = false;

    @Builder.Default
    private boolean blur = false;

    @Builder.Default
    private String blurStrength = "MEDIUM";
}
