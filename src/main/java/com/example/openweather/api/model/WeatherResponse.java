package com.example.openweather.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeatherResponse {
    @JsonProperty("weather")
    public WeatherBlock weather;
    @JsonProperty("temperature")
    public TemperatureBlock temperature;
    @JsonProperty("visibility")
    public Integer visibility;
    @JsonProperty("wind")
    public WindBlock wind;
    @JsonProperty("datetime")
    public Long datetime;
    @JsonProperty("sys")
    public SysBlock sys;
    @JsonProperty("timezone")
    public Integer timezone;
    @JsonProperty("name")
    public String name;

    public static class WeatherBlock {
        @JsonProperty("main")
        public String main;
        @JsonProperty("description")
        public String description;
    }

    public static class TemperatureBlock {
        @JsonProperty("temp")
        public Double temp;
        @JsonProperty("feels_like")
        public Double feelsLike;
    }

    public static class WindBlock {
        @JsonProperty("speed")
        public Double speed;
    }

    public static class SysBlock {
        @JsonProperty("sunrise")
        public Long sunrise;
        @JsonProperty("sunset")
        public Long sunset;
    }
}


