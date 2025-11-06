package com.example.openweather.api;

import java.time.Duration;
import java.util.Objects;

public final class OpenWeatherConfig {
    public final Duration cacheTtl;
    public final int maxCachedCities;
    public final Duration pollingInterval;
    public final int httpMaxRetries;
    public final String baseUrl;

    private OpenWeatherConfig(Duration cacheTtl, int maxCachedCities, Duration pollingInterval, int httpMaxRetries, String baseUrl) {
        this.cacheTtl = cacheTtl;
        this.maxCachedCities = maxCachedCities;
        this.pollingInterval = pollingInterval;
        this.httpMaxRetries = httpMaxRetries;
        this.baseUrl = baseUrl;
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Duration cacheTtl = Duration.ofMinutes(10);
        private int maxCachedCities = 10;
        private Duration pollingInterval = Duration.ofMinutes(5);
        private int httpMaxRetries = 2;
        private String baseUrl = Defaults.baseUrl();

        public Builder cacheTtl(Duration ttl) { this.cacheTtl = Objects.requireNonNull(ttl); return this; }
        public Builder maxCachedCities(int max) { this.maxCachedCities = max; return this; }
        public Builder pollingInterval(Duration interval) { this.pollingInterval = Objects.requireNonNull(interval); return this; }
        public Builder httpMaxRetries(int retries) { this.httpMaxRetries = Math.max(0, retries); return this; }
        public Builder baseUrl(String baseUrl) { this.baseUrl = Objects.requireNonNull(baseUrl); return this; }

        public OpenWeatherConfig build() {
            return new OpenWeatherConfig(cacheTtl, maxCachedCities, pollingInterval, httpMaxRetries, baseUrl);
        }
    }

    // Defaults with META-INF + system properties
    static final class Defaults {
        private static final java.util.Properties props = new java.util.Properties();
        static {
            try (var in = OpenWeatherConfig.class.getClassLoader().getResourceAsStream("META-INF/openweather-sdk.properties")) {
                if (in != null) props.load(in);
            } catch (Exception ignored) {}
        }
        static String get(String key, String def) {
            return System.getProperty(key, props.getProperty(key, def));
        }
        static String baseUrl() {
            return get("openweather.baseUrl", "https://api.openweathermap.org");
        }
    }
}


