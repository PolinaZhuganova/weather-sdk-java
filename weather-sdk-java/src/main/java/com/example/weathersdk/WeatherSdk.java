package com.example.weathersdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Core SDK class for interacting with OpenWeatherMap.
 *
 * Instances of this class should be created via {@link WeatherSdkManager}
 * to guarantee that only one instance per API key exists.
 */
public class WeatherSdk {

    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    private final String apiKey;
    private final Mode mode;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * LRU cache: maximum 10 cities. Key = normalized city name.
     */
    private final Map<String, CachedWeather> cache =
            Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedWeather> eldest) {
                    return size() > 10;
                }
            });

    private ScheduledExecutorService poller;

    /**
     * Package-private constructor, use {@link WeatherSdkManager#create(String, Mode)}.
     */
    WeatherSdk(String apiKey, Mode mode) {
        this.apiKey = apiKey;
        this.mode = mode;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        if (mode == Mode.POLLING) {
            startPolling();
        }
    }

    private void startPolling() {
        poller = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "weather-sdk-poller");
            t.setDaemon(true);
            return t;
        });

        // Refresh every 5 minutes
        poller.scheduleAtFixedRate(this::refreshAllCities, 0, 5, TimeUnit.MINUTES);
    }

    private void refreshAllCities() {
        // We copy keys to avoid ConcurrentModification while updating the map
        String[] cities;
        synchronized (cache) {
            cities = cache.keySet().toArray(new String[0]);
        }
        for (String city : cities) {
            try {
                WeatherData fresh = fetchFromApi(city);
                cache.put(city, new CachedWeather(fresh));
            } catch (WeatherSdkException e) {
                // In polling mode we do not propagate exceptions to the caller.
                // An implementation could log this instead.
            }
        }
    }

    /**
     * Returns current weather for the given city as a Java object.
     *
     * @param cityName city name
     * @return weather data
     * @throws WeatherSdkException if the API call fails or the response is invalid
     */
    public WeatherData getCurrentWeather(String cityName) throws WeatherSdkException {
        String normalized = normalizeCity(cityName);
        CachedWeather cached = cache.get(normalized);

        if (cached != null && cached.isFresh()) {
            return cached.getData();
        }

        WeatherData fresh = fetchFromApi(normalized);
        cache.put(normalized, new CachedWeather(fresh));
        return fresh;
    }

    /**
     * Returns current weather for the given city as a JSON string in the normalized
     * structure described in the task.
     *
     * @param cityName city name
     * @return JSON string
     * @throws WeatherSdkException if the API call fails
     */
    public String getCurrentWeatherJson(String cityName) throws WeatherSdkException {
        WeatherData data = getCurrentWeather(cityName);
        try {
            ObjectNode root = mapper.createObjectNode();

            ObjectNode weatherNode = root.putObject("weather");
            weatherNode.put("main", data.getMain());
            weatherNode.put("description", data.getDescription());

            ObjectNode tempNode = root.putObject("temperature");
            tempNode.put("temp", data.getTemp());
            tempNode.put("feels_like", data.getFeelsLike());

            root.put("visibility", data.getVisibility());

            ObjectNode windNode = root.putObject("wind");
            windNode.put("speed", data.getWindSpeed());

            root.put("datetime", data.getDatetime());

            ObjectNode sysNode = root.putObject("sys");
            sysNode.put("sunrise", data.getSunrise());
            sysNode.put("sunset", data.getSunset());

            root.put("timezone", data.getTimezone());
            root.put("name", data.getName());

            return mapper.writeValueAsString(root);
        } catch (IOException e) {
            throw new WeatherSdkException("Failed to serialize weather data to JSON", e);
        }
    }

    private String normalizeCity(String cityName) throws WeatherSdkException {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new WeatherSdkException("City name must not be empty");
        }
        return cityName.trim().toLowerCase();
    }

    private WeatherData fetchFromApi(String cityName) throws WeatherSdkException {
        try {
            String url = BASE_URL + "?q=" + cityName + "&appid=" + apiKey + "&units=metric";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new WeatherSdkException("API error: HTTP " + response.statusCode()
                        + ", body: " + response.body());
            }

            return mapToWeatherData(response.body());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherSdkException("Failed to fetch weather from API: " + e.getMessage(), e);
        }
    }

    private WeatherData mapToWeatherData(String json) throws WeatherSdkException {
        try {
            JsonNode root = mapper.readTree(json);

            WeatherData data = new WeatherData();

            JsonNode weatherArray = root.path("weather");
            if (weatherArray.isArray() && weatherArray.size() > 0) {
                JsonNode weather = weatherArray.get(0);
                data.setMain(weather.path("main").asText(""));
                data.setDescription(weather.path("description").asText(""));
            }

            JsonNode mainNode = root.path("main");
            data.setTemp(mainNode.path("temp").asDouble());
            data.setFeelsLike(mainNode.path("feels_like").asDouble());

            data.setVisibility(root.path("visibility").asInt());

            JsonNode windNode = root.path("wind");
            data.setWindSpeed(windNode.path("speed").asDouble());

            data.setDatetime(root.path("dt").asLong());
            JsonNode sysNode = root.path("sys");
            data.setSunrise(sysNode.path("sunrise").asLong());
            data.setSunset(sysNode.path("sunset").asLong());

            data.setTimezone(root.path("timezone").asInt());
            data.setName(root.path("name").asText(""));

            return data;
        } catch (IOException e) {
            throw new WeatherSdkException("Failed to parse weather API response", e);
        }
    }

    /**
     * Stops background polling (if enabled). After calling this method
     * the instance can no longer refresh data automatically.
     */
    public void shutdown() {
        if (poller != null) {
            poller.shutdownNow();
        }
    }

    public String getApiKey() {
        return apiKey;
    }

    public Mode getMode() {
        return mode;
    }
}
