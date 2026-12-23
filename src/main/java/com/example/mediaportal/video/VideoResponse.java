package com.example.mediaportal.video;

public record VideoResponse(Long id, String title, String url, int durationSeconds) {

    static VideoResponse from(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
