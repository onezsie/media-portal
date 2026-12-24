package com.example.mediaportal.podcast;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record EpisodeDto(
        @Schema(example = "1", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @Positive int episodeNumber,
        @Schema(example = "Как пишут сценарии")
        @NotBlank String title,
        @Schema(example = "https://example.org/1.mp3")
        @NotBlank @URL(regexp = "\\w+://[^:/?#\\s]\\S*") String audioUrl,
        @Schema(example = "600", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @Positive int durationSeconds
) {
    static EpisodeDto from(Episode episode) {
        return new EpisodeDto(episode.getEpisodeNumber(), episode.getTitle(),
                episode.getAudioUrl(), episode.getDurationSeconds());
    }
}
