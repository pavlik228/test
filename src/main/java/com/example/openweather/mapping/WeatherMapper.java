package com.example.openweather.mapping;

import com.example.openweather.api.model.WeatherResponse;
import com.example.openweather.http.dto.WeatherApiResponse;

public interface WeatherMapper {
    WeatherResponse toSdkResponse(WeatherApiResponse apiResponse);
}


