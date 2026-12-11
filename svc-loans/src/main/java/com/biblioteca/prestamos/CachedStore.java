package com.biblioteca.prestamos;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** "Base de datos" simulada en memoria (80 ms de latencia) con cache-aside sobre Redis. */
public class CachedStore<T> {

    public record Lookup<T>(T data, String source) {}

    private static final long DB_DELAY_MS = 80;

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final Class<T> type;
    private final String prefix;
    private final Duration ttl;
    private final Map<String, T> db = new ConcurrentHashMap<>();

    public CachedStore(StringRedisTemplate redis, ObjectMapper mapper, Class<T> type, String prefix, Duration ttl) {
        this.redis = redis;
        this.mapper = mapper;
        this.type = type;
        this.prefix = prefix;
        this.ttl = ttl;
    }

    public void save(String id, T value) {
        db.put(id, value);
        redis.delete(prefix + id);
    }

    public Optional<Lookup<T>> find(String id) {
        String key = prefix + id;
        try {
            String cached = redis.opsForValue().get(key);
            if (cached != null) {
                return Optional.of(new Lookup<>(mapper.readValue(cached, type), "CACHE Redis (~2ms)"));
            }
            pause();
            T value = db.get(id);
            if (value == null) {
                return Optional.empty();
            }
            redis.opsForValue().set(key, mapper.writeValueAsString(value), ttl);
            return Optional.of(new Lookup<>(value, "DATABASE (~80ms)"));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    public Optional<T> findInDb(String id) {
        return Optional.ofNullable(db.get(id));
    }

    private void pause() {
        try {
            Thread.sleep(DB_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
