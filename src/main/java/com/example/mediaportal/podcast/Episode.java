package com.example.mediaportal.podcast;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "episodes")
public class Episode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "podcast_id")
    private Podcast podcast;
    private int episodeNumber;
    private String title;
    private String audioUrl;
    private int durationSeconds;

    protected Episode() {
    }

    Episode(Podcast podcast, int episodeNumber, String title, String audioUrl, int durationSeconds) {
        this.podcast = podcast;
        this.episodeNumber = episodeNumber;
        this.title = title;
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    public int getEpisodeNumber() {
        return episodeNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
