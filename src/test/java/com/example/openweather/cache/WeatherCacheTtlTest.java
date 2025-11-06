package com.example.openweather.cache;

import com.example.openweather.api.model.WeatherResponse;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherCacheTtlTest {
    @Test
    void ttlZeroMakesEntriesImmediatelyStale() {
        WeatherCache cache = new WeatherCache(10, Duration.ZERO);
        WeatherResponse r = new WeatherResponse();
        r.name = "Rome";
        cache.put("rome", r);
        assertTrue(cache.getIfFresh("rome").isEmpty());
    }
}


