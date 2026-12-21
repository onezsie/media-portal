package com.example.mediaportal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:tc:postgresql:17-alpine:///media_portal")
class MediaPortalApplicationTest {

    @Test
    void createsContentTablesOnStartup(@Autowired JdbcTemplate jdbc) {
        var tables = jdbc.queryForList(
                "select table_name from information_schema.tables where table_schema = 'public'", String.class);

        assertThat(tables).contains("articles", "videos", "podcasts", "episodes");
    }

    @Test
    void deletingPodcastRemovesItsEpisodes(@Autowired JdbcTemplate jdbc) {
        Long podcastId = jdbc.queryForObject("insert into podcasts (title) values ('О кино') returning id", Long.class);
        jdbc.update("""
                insert into episodes (podcast_id, episode_number, title, audio_url, duration_seconds)
                values (?, 1, 'Немое кино', 'https://example.org/1.mp3', 600)
                """, podcastId);

        jdbc.update("delete from podcasts where id = ?", podcastId);

        Integer count = jdbc.queryForObject("select count(*) from episodes where podcast_id = ?", Integer.class, podcastId);
        assertThat(count).isZero();
    }
}
