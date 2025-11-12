package com.example.weathersdk;

/**
 * A dedicated exception type for all SDK failures.
 */
public class WeatherSdkException extends Exception {

    public WeatherSdkException(String message) {
        super(message);
    }

    public WeatherSdkException(String message, Throwable cause) {
        super(message, cause);
    }
}
