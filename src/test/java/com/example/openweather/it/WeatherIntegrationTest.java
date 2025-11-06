package com.example.openweather.it;

import com.example.openweather.api.OpenWeatherConfig;
import com.example.openweather.api.OpenWeatherMode;
import com.example.openweather.api.OpenWeatherClient;
import com.example.openweather.api.model.WeatherResponse;
import com.example.openweather.core.OpenWeatherSdk;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherIntegrationTest {
    private MockWebServer server;

    @BeforeEach
    void setup() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void mapsHappyPathFromMockServer() {
        String body = "{\n" +
            "  \"weather\": [{\"main\": \"Clouds\", \"description\": \"scattered clouds\"}],\n" +
            "  \"main\": {\"temp\": 269.6, \"feels_like\": 267.57},\n" +
            "  \"visibility\": 10000,\n" +
            "  \"wind\": {\"speed\": 1.38},\n" +
            "  \"dt\": 1675744800,\n" +
            "  \"sys\": {\"sunrise\": 1675751262, \"sunset\": 1675787560},\n" +
            "  \"timezone\": 3600,\n" +
            "  \"name\": \"Zocca\"\n" +
            "}";
        server.enqueue(new MockResponse().setResponseCode(200).setBody(body).addHeader("Content-Type", "application/json"));

        String baseUrl = server.url("/").toString();
        OpenWeatherConfig cfg = OpenWeatherConfig.builder()
            .baseUrl(baseUrl)
            .cacheTtl(Duration.ofMinutes(10))
            .maxCachedCities(10)
            .pollingInterval(Duration.ofMinutes(5))
            .httpMaxRetries(0)
            .build();

        OpenWeatherClient client = OpenWeatherSdk.getInstance("test-key", OpenWeatherMode.ON_DEMAND, cfg);
        WeatherResponse resp = client.getCurrentWeatherByCity("Zocca");
        assertEquals("Zocca", resp.name);
        assertEquals(269.6, resp.temperature.temp);
        client.close();
        OpenWeatherSdk.deleteInstance("test-key");
    }
}


