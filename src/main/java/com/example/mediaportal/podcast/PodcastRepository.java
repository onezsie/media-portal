package com.example.mediaportal.podcast;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {

    @Override
    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAll();
}
