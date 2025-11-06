package com.example.openweather.http.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherApiResponse {
    @JsonProperty("weather")
    public List<WeatherItem> weather;
    @JsonProperty("main")
    public MainBlock main;
    @JsonProperty("visibility")
    public Integer visibility;
    @JsonProperty("wind")
    public WindBlock wind;
    @JsonProperty("dt")
    public Long dt;
    @JsonProperty("sys")
    public SysBlock sys;
    @JsonProperty("timezone")
    public Integer timezone;
    @JsonProperty("name")
    public String name;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WeatherItem {
        @JsonProperty("main")
        public String main;
        @JsonProperty("description")
        public String description;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MainBlock {
        @JsonProperty("temp")
        public Double temp;
        @JsonProperty("feels_like")
        public Double feelsLike;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WindBlock {
        @JsonProperty("speed")
        public Double speed;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SysBlock {
        @JsonProperty("sunrise")
        public Long sunrise;
        @JsonProperty("sunset")
        public Long sunset;
    }
}


