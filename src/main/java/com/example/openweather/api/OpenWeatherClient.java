package com.example.openweather.api;

import com.example.openweather.api.model.WeatherResponse;

public interface OpenWeatherClient {
    WeatherResponse getCurrentWeatherByCity(String cityName);
    void close();
}


