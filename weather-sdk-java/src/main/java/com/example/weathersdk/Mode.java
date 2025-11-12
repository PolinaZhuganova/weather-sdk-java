package com.example.weathersdk;

/**
 * Mode of operation for the WeatherSdk.
 *
 * ON_DEMAND - update weather information only when the user requests it.
 * POLLING   - periodically refresh weather information in the background.
 */
public enum Mode {
    ON_DEMAND,
    POLLING
}
