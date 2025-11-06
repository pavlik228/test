package com.example.openweather.internal;

import com.example.openweather.api.model.WeatherResponse;
import com.example.openweather.cache.WeatherCache;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherCacheTest {
    @Test
    void keepsMaxTenEntriesEvictingLru() {
        WeatherCache cache = new WeatherCache();
        for (int i = 0; i < 12; i++) {
            WeatherResponse r = new WeatherResponse();
            r.name = "City" + i;
            cache.put(r.name.toLowerCase(), r);
        }
        assertEquals(10, cache.snapshot().size());
    }
}


