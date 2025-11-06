package com.example.openweather.exception;

public class OpenWeatherApiException extends OpenWeatherException {
    private final int statusCode;

    public OpenWeatherApiException(int statusCode, String message) {
        super("API error (" + statusCode + "): " + message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}


