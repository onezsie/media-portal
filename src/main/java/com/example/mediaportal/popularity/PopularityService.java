package com.example.mediaportal.popularity;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class PopularityService {

    private final StringRedisTemplate redis;

    public PopularityService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void recordView(String path) {
        Instant hour = Instant.now().truncatedTo(ChronoUnit.HOURS);
        String key = "views:" + hour;
        redis.opsForZSet().incrementScore(key, path, 1);
        redis.expireAt(key, hour.plus(1, ChronoUnit.HOURS));
    }

    public void remove(String path) {
        redis.opsForZSet().remove(currentKey(), path);
    }

    public List<PopularContent> getPopular() {
        return redis.opsForZSet().reverseRangeWithScores(currentKey(), 0, 9).stream()
                .map(item -> new PopularContent(item.getValue(), item.getScore().longValue()))
                .toList();
    }

    private String currentKey() {
        return "views:" + Instant.now().truncatedTo(ChronoUnit.HOURS);
    }
}
