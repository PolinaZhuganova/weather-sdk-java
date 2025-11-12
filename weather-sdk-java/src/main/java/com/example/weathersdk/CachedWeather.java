package com.example.weathersdk;

import java.time.Instant;

/**
 * Internal wrapper for cached weather data with timestamp.
 */
class CachedWeather {

    private final WeatherData data;
    private final Instant fetchedAt;

    CachedWeather(WeatherData data) {
        this.data = data;
        this.fetchedAt = Instant.now();
    }

    WeatherData getData() {
        return data;
    }

    /**
     * Returns true if the data is not older than 10 minutes.
     */
    boolean isFresh() {
        Instant tenMinutesAgo = Instant.now().minusSeconds(10 * 60);
        return fetchedAt.isAfter(tenMinutesAgo) || fetchedAt.equals(tenMinutesAgo);
    }
}
