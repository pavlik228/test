package com.example.openweather.http;

import com.example.openweather.http.dto.WeatherApiResponse;

public interface OpenWeatherHttpClient {
    WeatherApiResponse getCurrentWeatherByCity(String cityName);
}


