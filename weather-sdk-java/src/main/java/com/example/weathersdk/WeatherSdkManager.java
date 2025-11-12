package com.example.weathersdk;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory and lifecycle manager for {@link WeatherSdk} instances.
 *
 * Guarantees that only one instance per API key can exist at the same time.
 */
public final class WeatherSdkManager {

    private static final Map<String, WeatherSdk> INSTANCES = new ConcurrentHashMap<>();

    private WeatherSdkManager() {
        // no instances
    }

    /**
     * Creates a new SDK instance for the given API key and mode.
     * If an instance for this key already exists, it is returned instead of creating a new one.
     *
     * @param apiKey OpenWeatherMap API key
     * @param mode   behaviour mode (ON_DEMAND or POLLING)
     * @return SDK instance
     */
    public static WeatherSdk create(String apiKey, Mode mode) {
        String normalizedKey = apiKey == null ? "" : apiKey.trim();
        return INSTANCES.computeIfAbsent(normalizedKey, k -> new WeatherSdk(normalizedKey, mode));
    }

    /**
     * Deletes the SDK instance for the given API key (if it exists) and stops
     * its internal polling thread.
     *
     * @param apiKey OpenWeatherMap API key
     */
    public static void delete(String apiKey) {
        String normalizedKey = apiKey == null ? "" : apiKey.trim();
        WeatherSdk sdk = INSTANCES.remove(normalizedKey);
        if (sdk != null) {
            sdk.shutdown();
        }
    }
}
