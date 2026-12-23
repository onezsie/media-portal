package com.example.mediaportal;

import com.example.mediaportal.article.ArticleResponse;
import com.example.mediaportal.podcast.PodcastResponse;
import com.example.mediaportal.video.VideoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    RedisCacheManagerBuilderCustomizer contentCaches(ObjectMapper mapper) {
        return builder -> builder
                .withCacheConfiguration("articles", jsonCache(mapper, ArticleResponse.class))
                .withCacheConfiguration("videos", jsonCache(mapper, VideoResponse.class))
                .withCacheConfiguration("podcasts", jsonCache(mapper, PodcastResponse.class));
    }

    private RedisCacheConfiguration jsonCache(ObjectMapper mapper, Class<?> type) {
        var serializer = new Jackson2JsonRedisSerializer<>(mapper, type);
        return RedisCacheConfiguration.defaultCacheConfig()
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));
    }
}
