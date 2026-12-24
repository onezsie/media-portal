package com.example.mediaportal.article;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ArticleRequest(
        @Schema(example = "Как снимали первый фильм")
        @NotBlank String title,
        @Schema(example = "Съёмки прошли в Екатеринбурге.")
        @NotBlank String body,
        @Schema(example = "Мария")
        @NotBlank String author,
        @Schema(example = "2026-12-10")
        @NotNull LocalDate publicationDate
) {
}
