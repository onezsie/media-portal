package com.example.mediaportal.podcast;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PodcastService {

    private final PodcastRepository repository;

    public PodcastService(PodcastRepository repository) {
        this.repository = repository;
    }

    public PodcastResponse create(PodcastRequest request) {
        return save(new Podcast(), request);
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> getAll() {
        return repository.findAll().stream().map(PodcastResponse::from).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable("podcasts")
    public PodcastResponse getById(Long id) {
        return PodcastResponse.from(findPodcast(id));
    }

    @Transactional
    @CacheEvict(value = "podcasts", key = "#id")
    public PodcastResponse update(Long id, PodcastRequest request) {
        return save(findPodcast(id), request);
    }

    @Transactional
    @CacheEvict("podcasts")
    public void delete(Long id) {
        repository.delete(findPodcast(id));
    }

    private Podcast findPodcast(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Подкаст не найден: " + id));
    }

    private PodcastResponse save(Podcast podcast, PodcastRequest request) {
        podcast.setTitle(request.title());
        podcast.getEpisodes().clear();
        for (EpisodeDto episode : request.episodes()) {
            podcast.addEpisode(episode.episodeNumber(), episode.title(), episode.audioUrl(), episode.durationSeconds());
        }
        return PodcastResponse.from(repository.save(podcast));
    }
}
