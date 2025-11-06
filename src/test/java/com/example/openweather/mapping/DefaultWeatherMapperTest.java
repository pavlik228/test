package com.example.openweather.mapping;

import com.example.openweather.api.model.WeatherResponse;
import com.example.openweather.http.dto.WeatherApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DefaultWeatherMapperTest {
    @Test
    void mapsDtoToSdkResponse() throws Exception {
        String json = "{\n" +
            "  \"weather\": [{\"main\": \"Clouds\", \"description\": \"scattered clouds\"}],\n" +
            "  \"main\": {\"temp\": 269.6, \"feels_like\": 267.57},\n" +
            "  \"visibility\": 10000,\n" +
            "  \"wind\": {\"speed\": 1.38},\n" +
            "  \"dt\": 1675744800,\n" +
            "  \"sys\": {\"sunrise\": 1675751262, \"sunset\": 1675787560},\n" +
            "  \"timezone\": 3600,\n" +
            "  \"name\": \"Zocca\"\n" +
            "}";

        ObjectMapper om = new ObjectMapper();
        WeatherApiResponse dto = om.readValue(json, WeatherApiResponse.class);
        DefaultWeatherMapper mapper = new DefaultWeatherMapper();
        WeatherResponse resp = mapper.toSdkResponse(dto);

        assertNotNull(resp);
        assertEquals("Clouds", resp.weather.main);
        assertEquals("scattered clouds", resp.weather.description);
        assertEquals(269.6, resp.temperature.temp);
        assertEquals(267.57, resp.temperature.feelsLike);
        assertEquals(10000, resp.visibility);
        assertEquals(1.38, resp.wind.speed);
        assertEquals(1675744800L, resp.datetime);
        assertEquals(1675751262L, resp.sys.sunrise);
        assertEquals(1675787560L, resp.sys.sunset);
        assertEquals(3600, resp.timezone);
        assertEquals("Zocca", resp.name);
    }
}


