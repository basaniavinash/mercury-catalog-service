package com.mercury.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercury.model.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.time.Duration;
import java.util.Optional;

@Component
@Slf4j
public class CatalogItemCache {

    private static final Duration ITEM_TTL = Duration.ofMinutes(10);
    private static final Duration MISS_TTL = Duration.ofSeconds(60);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public CatalogItemCache(StringRedisTemplate stringRedisTemplate,
                            ObjectMapper objectMapper) {
        this.redis = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    private String itemKey(BigInteger id) {
        return "catalog:item:id:" + id;
    }

    private String missKey(BigInteger id) {
        return "catalog:item:id:" + id + ":missing";
    }

    public Optional<Item> getById(BigInteger id) {
        if (Boolean.TRUE.equals(redis.hasKey(missKey(id)))) {
            return Optional.empty();
        }

        String json = redis.opsForValue().get(itemKey(id));
        if (json == null) return Optional.empty();

        try {
            log.info("found Item id:{} in cache value:{}", id, json);
            return Optional.of(objectMapper.readValue(json, Item.class));
        } catch (Exception e) {
            // Don’t let a bad cached value break the service; evict and force DB refill next time.
            log.warn("Bad cache JSON for key={}, evicting. err={}", itemKey(id), e.toString());
            redis.delete(itemKey(id));
            return Optional.empty();
        }
    }

    public void put(Item item) {
        if (item == null || item.getId() == null) return;

        try {
            String json = objectMapper.writeValueAsString(item);
            redis.opsForValue().set(itemKey(item.getId()), json, ITEM_TTL);
            redis.delete(missKey(item.getId()));
        } catch (JsonProcessingException e) {
            // Cache failure should not fail the request path.
            log.warn("Failed to write item to cache id={}, err={}", item.getId(), e.toString());
        }
    }

    public void markMissing(BigInteger id) {
        redis.opsForValue().set(missKey(id), "1", MISS_TTL);
        redis.delete(itemKey(id));
    }

    public void evictById(BigInteger id) {
        redis.delete(itemKey(id));
        redis.delete(missKey(id));
    }
}