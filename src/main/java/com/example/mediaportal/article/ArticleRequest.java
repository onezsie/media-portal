package com.example.mediaportal.article;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ArticleRequest(
        @NotBlank String title,
        @NotBlank String body,
        @NotBlank String author,
        @NotNull LocalDate publicationDate
) {
}
