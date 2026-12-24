package com.example.mediaportal.podcast;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PodcastRequest(
        @Schema(example = "О кино")
        @NotBlank String title,
        @NotNull List<@NotNull @Valid EpisodeDto> episodes
) {
}
