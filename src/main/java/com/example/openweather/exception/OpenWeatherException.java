package com.example.openweather.exception;

public class OpenWeatherException extends RuntimeException {
    public OpenWeatherException(String message) {
        super(message);
    }
    public OpenWeatherException(String message, Throwable cause) {
        super(message, cause);
    }
}


