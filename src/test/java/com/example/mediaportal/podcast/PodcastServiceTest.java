package com.example.mediaportal.podcast;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PodcastServiceTest {

    @Test
    void replacesEpisodesWhenUpdatingPodcast() {
        PodcastRepository repository = mock(PodcastRepository.class);
        PodcastService service = new PodcastService(repository);
        Podcast podcast = new Podcast();
        podcast.addEpisode(1, "Сценарий", "https://example.org/1.mp3", 100);
        when(repository.findById(2L)).thenReturn(Optional.of(podcast));
        when(repository.save(podcast)).thenReturn(podcast);
        var episode = new EpisodeDto(1, "Режиссура", "https://example.org/2.mp3", 90);

        var result = service.update(2L, new PodcastRequest("О кино", List.of(episode)));

        assertThat(result.title()).isEqualTo("О кино");
        assertThat(result.episodes()).containsExactly(episode);
    }
}
