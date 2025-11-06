package com.example.openweather.core;

import com.example.openweather.api.OpenWeatherClient;
import com.example.openweather.api.OpenWeatherConfig;
import com.example.openweather.api.OpenWeatherMode;
import com.example.openweather.api.model.WeatherResponse;
import com.example.openweather.cache.WeatherCache;
import com.example.openweather.exception.OpenWeatherValidationException;
import com.example.openweather.http.OpenWeatherHttpClient;
import com.example.openweather.http.OpenWeatherJdkClient;
import com.example.openweather.mapping.DefaultWeatherMapper;
import com.example.openweather.mapping.WeatherMapper;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class OpenWeatherSdk implements OpenWeatherClient {
    private static final ConcurrentMap<String, OpenWeatherSdk> KEY_TO_INSTANCE = new ConcurrentHashMap<>();

    public static OpenWeatherSdk getInstance(String apiKey, OpenWeatherMode mode) {
        return getInstance(apiKey, mode, null);
    }

    public static OpenWeatherSdk getInstance(String apiKey, OpenWeatherMode mode, OpenWeatherConfig config) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OpenWeatherValidationException("API key must be provided");
        }
        OpenWeatherConfig effective = config == null ? OpenWeatherConfig.builder().build() : config;
        return KEY_TO_INSTANCE.compute(apiKey, (k, existing) -> existing != null ? existing :
            new OpenWeatherSdk(apiKey, mode, effective));
    }

    public static void deleteInstance(String apiKey) {
        OpenWeatherSdk removed = KEY_TO_INSTANCE.remove(apiKey);
        if (removed != null) {
            removed.close();
        }
    }

    private final String apiKey;
    private final OpenWeatherMode mode;
    private final WeatherCache cache;
    private final OpenWeatherHttpClient httpClient;
    private final WeatherMapper mapper;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    private final ScheduledExecutorService scheduler;
    private ScheduledFuture<?> pollingTask;
    private final Duration pollingInterval;

    public OpenWeatherSdk(String apiKey, OpenWeatherMode mode, OpenWeatherConfig config) {
        this.apiKey = apiKey;
        this.mode = Objects.requireNonNullElse(mode, OpenWeatherMode.ON_DEMAND);
        this.httpClient = new OpenWeatherJdkClient(apiKey, config.httpMaxRetries, config.baseUrl);
        this.mapper = new DefaultWeatherMapper();
        this.cache = new WeatherCache(config.maxCachedCities, config.cacheTtl);
        this.pollingInterval = config.pollingInterval;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "openweather-poller-" + apiKey.hashCode());
            t.setDaemon(true);
            return t;
        });
        if (this.mode == OpenWeatherMode.POLLING) {
            startPolling();
        }
    }

    @Override
    public WeatherResponse getCurrentWeatherByCity(String cityName) {
        ensureOpen();
        String key = normalizeCityKey(cityName);
        Optional<WeatherResponse> cached = cache.getIfFresh(key);
        if (cached.isPresent()) {
            return cached.get();
        }
        var dto = httpClient.getCurrentWeatherByCity(cityName);
        WeatherResponse mapped = mapper.toSdkResponse(dto);
        cache.put(key, mapped);
        return mapped;
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            stopPolling();
            cache.clear();
        }
    }

    private void startPolling() {
        if (pollingTask != null && !pollingTask.isCancelled()) {
            return;
        }
        pollingTask = scheduler.scheduleAtFixedRate(this::pollAll, pollingInterval.toSeconds(),
            pollingInterval.toSeconds(), TimeUnit.SECONDS);
    }

    private void stopPolling() {
        if (pollingTask != null) {
            pollingTask.cancel(false);
            pollingTask = null;
        }
        scheduler.shutdownNow();
    }

    private void pollAll() {
        try {
            var snapshot = cache.snapshot();
            Set<String> cities = snapshot.keySet();
            for (String cityKey : cities) {
                try {
                    var dto = httpClient.getCurrentWeatherByCity(cityKey);
                    WeatherResponse updated = mapper.toSdkResponse(dto);
                    cache.put(cityKey, updated);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void ensureOpen() {
        if (closed.get()) {
            throw new OpenWeatherValidationException("Client is closed");
        }
    }

    private static String normalizeCityKey(String city) {
        if (city == null || city.isBlank()) {
            throw new OpenWeatherValidationException("City name must be provided");
        }
        return city.trim().toLowerCase();
    }
}


