package com.example.mediaportal.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @NotBlank String title,
        @NotBlank @URL(regexp = "\\w+://[^:/?#\\s]\\S*") String url,
        @Positive int durationSeconds
) {
}
