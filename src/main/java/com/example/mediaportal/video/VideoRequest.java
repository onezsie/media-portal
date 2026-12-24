package com.example.mediaportal.video;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @Schema(example = "Трейлер")
        @NotBlank String title,
        @Schema(example = "https://example.org/trailer.mp4")
        @NotBlank @URL(regexp = "\\w+://[^:/?#\\s]\\S*") String url,
        @Schema(example = "90", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @Positive int durationSeconds
) {
}
