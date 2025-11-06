# OpenWeather Java SDK (Java 21)

A production-ready SDK to access the OpenWeather Current Weather API with:

- Caching (LRU, max 10 cities) with 10-minute TTL
- On-demand and polling modes
- Singleton-per-API-key constraint with delete method
- Clear exceptions and JSON mapping to a stable schema
- Java 21, Jackson, SLF4J

## Installation

This repository is a Maven project. Build locally:

```bash
mvn -q -DskipTests package
```

Use the JAR from `target/openweather-sdk-0.1.0-SNAPSHOT.jar` in your project.

## Usage

### Create a client
```java
import com.example.openweather.api.*;
import com.example.openweather.core.OpenWeatherSdk;

OpenWeatherClient client = OpenWeatherSdk.getInstance("YOUR_API_KEY", OpenWeatherMode.ON_DEMAND);
```

### Fetch current weather by city name
```java
var weather = client.getCurrentWeatherByCity("London");
System.out.println(weather.name + " temp=" + weather.temperature.temp);
```

The returned object maps to this JSON structure:
```json
{
  "weather": { "main": "Clouds", "description": "scattered clouds" },
  "temperature": { "temp": 269.6, "feels_like": 267.57 },
  "visibility": 10000,
  "wind": { "speed": 1.38 },
  "datetime": 1675744800,
  "sys": { "sunrise": 1675751262, "sunset": 1675787560 },
  "timezone": 3600,
  "name": "Zocca"
}
```

### Polling mode
```java
OpenWeatherClient client = OpenWeatherSdk.getInstance("YOUR_API_KEY", OpenWeatherMode.POLLING);
// background polling refreshes cached cities every 5 minutes
```

### Configuration (optional)
```java
import java.time.Duration;

OpenWeatherConfig cfg = OpenWeatherConfig.builder()
    .cacheTtl(Duration.ofMinutes(10))      // freshness window
    .maxCachedCities(10)                   // LRU capacity
    .pollingInterval(Duration.ofMinutes(5))// background refresh
    .httpMaxRetries(2)                     // retry on transient network failures
    .build();

OpenWeatherClient client = OpenWeatherSdk.getInstance("YOUR_API_KEY", OpenWeatherMode.POLLING, cfg);
```

### Delete client (per API key)
```java
OpenWeatherSdk.deleteInstance("YOUR_API_KEY");
```

## Error Handling
- Network failures: `OpenWeatherNetworkException`
- API errors (4xx/5xx): `OpenWeatherApiException`
- Validation/usage issues: `OpenWeatherValidationException`

All methods throw exceptions on failure with descriptive messages.

Retries: network calls use a small configurable retry with linear backoff (default 2 attempts).

## Examples
See `examples/` for runnable examples for on-demand and polling modes.

## Notes
- Cache keeps at most 10 cities and evicts least-recently-used.
- Weather data is considered fresh for 10 minutes; otherwise a new API call is made.
- Polling mode refreshes all known cities every 5 minutes.

## Building & Testing
```bash
mvn test
```


