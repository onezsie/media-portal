package com.example.mediaportal.video;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VideoService {

    private final VideoRepository repository;

    public VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    public VideoResponse create(VideoRequest request) {
        return save(new Video(), request);
    }

    public List<VideoResponse> getAll() {
        return repository.findAll().stream().map(VideoResponse::from).toList();
    }

    public VideoResponse getById(Long id) {
        return VideoResponse.from(findVideo(id));
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        return save(findVideo(id), request);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findVideo(id));
    }

    private Video findVideo(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Видео не найдено: " + id));
    }

    private VideoResponse save(Video video, VideoRequest request) {
        video.update(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(repository.save(video));
    }
}
