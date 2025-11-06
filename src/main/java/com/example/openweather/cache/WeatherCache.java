package com.example.openweather.cache;

import com.example.openweather.api.model.WeatherResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class WeatherCache {
    private final int maxEntries;
    private final Duration ttl;

    private static final class Entry {
        final WeatherResponse value;
        final Instant storedAt;
        Entry(WeatherResponse value, Instant storedAt) {
            this.value = value;
            this.storedAt = storedAt;
        }
    }

    private final Map<String, Entry> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
            return size() > maxEntries;
        }
    };

    public WeatherCache() {
        this(10, Duration.ofMinutes(10));
    }
    public WeatherCache(int maxEntries, Duration ttl) {
        this.maxEntries = maxEntries;
        this.ttl = ttl;
    }

    public synchronized Optional<WeatherResponse> getIfFresh(String cityKey) {
        Entry entry = cache.get(cityKey);
        if (entry == null) {
            return Optional.empty();
        }
        if (ttl.isZero() || Instant.now().isAfter(entry.storedAt.plus(ttl))) {
            cache.remove(cityKey);
            return Optional.empty();
        }
        return Optional.of(entry.value);
    }

    public synchronized void put(String cityKey, WeatherResponse value) {
        cache.put(cityKey, new Entry(value, Instant.now()));
    }

    public synchronized Map<String, WeatherResponse> snapshot() {
        return cache.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().value)
        );
    }

    public synchronized void clear() {
        cache.clear();
    }
}


