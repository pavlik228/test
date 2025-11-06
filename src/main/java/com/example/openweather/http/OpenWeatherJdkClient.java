package com.example.openweather.http;

import com.example.openweather.exception.OpenWeatherApiException;
import com.example.openweather.exception.OpenWeatherNetworkException;
import com.example.openweather.http.dto.WeatherApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

public class OpenWeatherJdkClient implements OpenWeatherHttpClient {
    private static final Logger log = LoggerFactory.getLogger(OpenWeatherJdkClient.class);
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;
    private final int maxRetries;
    private final String baseUrl;
    private final Duration timeout = Duration.ofSeconds(15);

    public OpenWeatherJdkClient(String apiKey, int maxRetries, String baseUrl) {
        this.httpClient = HttpClient.newBuilder().connectTimeout(timeout).build();
        this.apiKey = apiKey;
        this.maxRetries = Math.max(0, maxRetries);
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Override
    public WeatherApiResponse getCurrentWeatherByCity(String cityName) {
        int attempt = 0;
        Exception last = null;
        String cid = UUID.randomUUID().toString();
        while (attempt <= maxRetries) {
            try {
                URI uri = URI.create(baseUrl + "/data/2.5/weather?q=" +
                    URLEncoder.encode(cityName, StandardCharsets.UTF_8) + "&appid=" +
                    URLEncoder.encode(apiKey, StandardCharsets.UTF_8));

                HttpRequest req = HttpRequest.newBuilder()
                    .GET()
                    .uri(uri)
                    .timeout(timeout)
                    .build();

                long start = System.nanoTime();
                if (log.isDebugEnabled()) {
                    log.debug("[{}] → GET {}", cid, maskAppId(uri.toString()));
                }
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                long ms = (System.nanoTime() - start) / 1_000_000;
                if (log.isDebugEnabled()) {
                    log.debug("[{}] ← {} ({} ms)", cid, resp.statusCode(), ms);
                }

                if (resp.statusCode() >= 400) {
                    throw new OpenWeatherApiException(resp.statusCode(), resp.body());
                }

                String body = resp.body();
                if (body == null || body.isEmpty()) {
                    throw new OpenWeatherNetworkException("Empty response from API", null);
                }
                return objectMapper.readValue(body, WeatherApiResponse.class);
            } catch (OpenWeatherApiException e) {
                throw e;
            } catch (IOException | InterruptedException e) {
                last = e;
                if (attempt == maxRetries) break;
                try { Thread.sleep(200L * (attempt + 1)); } catch (InterruptedException ignored) {}
                attempt++;
            } catch (Exception e) {
                last = e;
                break;
            }
        }
        throw new OpenWeatherNetworkException("Failed to call OpenWeather API", last);
    }

    private static String maskAppId(String url) {
        return url.replaceAll("appid=[^&]+", "appid=***");
    }
}


