package com.example.mediaportal.podcast;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record EpisodeDto(
        @Positive int episodeNumber,
        @NotBlank String title,
        @NotBlank @URL(regexp = "\\w+://[^:/?#\\s]\\S*") String audioUrl,
        @Positive int durationSeconds
) {
    static EpisodeDto from(Episode episode) {
        return new EpisodeDto(episode.getEpisodeNumber(), episode.getTitle(),
                episode.getAudioUrl(), episode.getDurationSeconds());
    }
}
