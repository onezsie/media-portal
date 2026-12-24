package com.example.mediaportal;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;

import java.util.stream.Stream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:tc:postgresql:17-alpine:///media_portal")
@AutoConfigureMockMvc
class ContentApiTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class RedisConfig {

        @Bean
        @ServiceConnection(name = "redis")
        GenericContainer<?> redis() {
            return new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);
        }
    }

    private final MockMvc mvc;
    private final ObjectMapper mapper;
    private final StringRedisTemplate redisTemplate;

    @Autowired
    ContentApiTest(MockMvc mvc, ObjectMapper mapper, StringRedisTemplate redisTemplate) {
        this.mvc = mvc;
        this.mapper = mapper;
        this.redisTemplate = redisTemplate;
    }

    @Test
    void publishesApiDocumentation() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/articles'].post").exists())
                .andExpect(jsonPath("$.paths['/api/videos/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/podcasts/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/popular'].get").exists());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    static Stream<Arguments> contentExamples() {
        return Stream.of(
                arguments("/api/articles", """
                        {"title":"Новинки", "body":"Книги декабря", "author":"Олег", "publicationDate":"2026-12-10"}
                        """, """
                        {"title":"Обзор", "body":"Новые книги", "author":"Мария", "publicationDate":"2026-12-11"}
                        """),
                arguments("/api/videos", """
                        {"title":"Трейлер", "url":"https://example.org/trailer.mp4", "durationSeconds":90}
                        """, """
                        {"title":"Фильм", "url":"https://example.org/film.mp4", "durationSeconds":5400}
                        """),
                arguments("/api/podcasts", """
                        {"title":"О кино", "episodes":[
                            {"episodeNumber":1, "title":"Сценарий", "audioUrl":"https://example.org/1.mp3", "durationSeconds":80},
                            {"episodeNumber":2, "title":"Съёмки", "audioUrl":"https://example.org/2.mp3", "durationSeconds":125}
                        ]}
                        """, """
                        {"title":"История кино", "episodes":[
                            {"episodeNumber":1, "title":"Истоки", "audioUrl":"https://example.org/3.mp3", "durationSeconds":300}
                        ]}
                        """)
        );
    }

    @ParameterizedTest
    @MethodSource("contentExamples")
    void contentCrud(String path, String input, String update) throws Exception {
        String result = mvc.perform(post(path).contentType(APPLICATION_JSON).content(input))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(content().json(input))
                .andReturn().getResponse().getContentAsString(UTF_8);

        long id = mapper.readTree(result).get("id").asLong();
        String url = path + "/" + id;
        mvc.perform(post(path).contentType(APPLICATION_JSON).content(input).accept("text/plain"))
                .andExpect(status().isNotAcceptable());
        mvc.perform(put(url).contentType(APPLICATION_JSON).content(update).accept("text/plain"))
                .andExpect(status().isNotAcceptable());
        String cacheKey = path.substring(path.lastIndexOf('/') + 1) + "::" + id;
        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().json(result));
        assertThat(redisTemplate.hasKey(cacheKey)).isTrue();
        mvc.perform(get(url)).andExpect(content().json(result));
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().json("[" + result + "]"));
        mvc.perform(head(url)).andExpect(status().isOk());
        mvc.perform(get(url).accept("text/plain")).andExpect(status().isNotAcceptable());
        mvc.perform(get("/api/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].path").value(url))
                .andExpect(jsonPath("$[0].views").value(2));

        mvc.perform(put(url).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(content().json(update));
        assertThat(redisTemplate.hasKey(cacheKey)).isFalse();
        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().json(update));

        assertThat(redisTemplate.hasKey(cacheKey)).isTrue();
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        assertThat(redisTemplate.hasKey(cacheKey)).isFalse();
        mvc.perform(get(path)).andExpect(content().json("[]"));
        mvc.perform(get(url))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").isNotEmpty());
        mvc.perform(put(url).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isNotFound());
        mvc.perform(delete(url)).andExpect(status().isNotFound());
        mvc.perform(get("/api/popular")).andExpect(content().json("[]"));
    }

    static Stream<Arguments> invalidContent() {
        return Stream.of(
                arguments("/api/articles", """
                        {"title":"   ", "body":"Текст", "author":"Олег", "publicationDate":"2026-12-10"}
                        """, "title"),
                arguments("/api/videos", """
                        {"title":"Трейлер", "url":"не ссылка", "durationSeconds":90}
                        """, "url"),
                arguments("/api/videos", """
                        {"title":"Трейлер", "url":"https://example.org/trailer.mp4", "durationSeconds":0}
                        """, "durationSeconds"),
                arguments("/api/videos", """
                        {"title":"Трейлер", "url":"https://", "durationSeconds":1}
                        """, "url"),
                arguments("/api/videos", """
                        {"title":"Трейлер", "url":"https://:443/media.mp4", "durationSeconds":1}
                        """, "url"),
                arguments("/api/podcasts", """
                        {"title":"О кино"}
                        """, "episodes"),
                arguments("/api/podcasts", """
                        {"title":"О кино", "episodes":[null]}
                        """, "episodes[0]"),
                arguments("/api/podcasts", """
                        {"title":"О кино", "episodes":[
                            {"episodeNumber":0, "title":"Дебют", "audioUrl":"https://example.org/1.mp3", "durationSeconds":5}
                        ]}
                        """, "episodes[0].episodeNumber"),
                arguments("/api/podcasts", """
                        {"title":"О кино", "episodes":[
                            {"episodeNumber":1, "title":"Дебют", "audioUrl":"https://:443/file.mp3", "durationSeconds":5}
                        ]}
                        """, "episodes[0].audioUrl")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidContent")
    void rejectsInvalidContent(String path, String input, String field) throws Exception {
        mvc.perform(post(path).contentType(APPLICATION_JSON).content(input))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail", containsString(field)));
    }

    @Test
    void rejectsFractionalDuration() throws Exception {
        mvc.perform(post("/api/videos").contentType(APPLICATION_JSON).content("""
                        {"title":"Трейлер", "url":"https://example.org/trailer.mp4", "durationSeconds":1.5}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rejectsInvalidDate() throws Exception {
        mvc.perform(post("/api/articles").contentType(APPLICATION_JSON).content("""
                        {"title":"Кино", "body":"Обзор", "author":"Олег", "publicationDate":"2026-02-30"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }
}
