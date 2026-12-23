package com.example.mediaportal.podcast;

import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeDto> episodes) {

    static PodcastResponse from(Podcast podcast) {
        List<EpisodeDto> episodes = podcast.getEpisodes().stream().map(EpisodeDto::from).toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
