package com.example.openweather.mapping;

import com.example.openweather.api.model.WeatherResponse;
import com.example.openweather.http.dto.WeatherApiResponse;

public class DefaultWeatherMapper implements WeatherMapper {
    @Override
    public WeatherResponse toSdkResponse(WeatherApiResponse dto) {
        WeatherResponse resp = new WeatherResponse();

        if (dto.weather != null && !dto.weather.isEmpty()) {
            WeatherResponse.WeatherBlock wb = new WeatherResponse.WeatherBlock();
            wb.main = dto.weather.getFirst().main;
            wb.description = dto.weather.getFirst().description;
            resp.weather = wb;
        }

        if (dto.main != null) {
            WeatherResponse.TemperatureBlock tb = new WeatherResponse.TemperatureBlock();
            tb.temp = dto.main.temp;
            tb.feelsLike = dto.main.feelsLike;
            resp.temperature = tb;
        }

        resp.visibility = dto.visibility;

        if (dto.wind != null) {
            WeatherResponse.WindBlock wind = new WeatherResponse.WindBlock();
            wind.speed = dto.wind.speed;
            resp.wind = wind;
        }

        resp.datetime = dto.dt;
        resp.timezone = dto.timezone;
        resp.name = dto.name;

        if (dto.sys != null) {
            WeatherResponse.SysBlock sys = new WeatherResponse.SysBlock();
            sys.sunrise = dto.sys.sunrise;
            sys.sunset = dto.sys.sunset;
            resp.sys = sys;
        }

        return resp;
    }
}


