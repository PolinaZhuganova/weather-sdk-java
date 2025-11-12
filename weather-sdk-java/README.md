
# Weather SDK (Java)

This project is a small Java SDK for accessing the OpenWeatherMap API and retrieving current weather data for a city.

It is implemented according to the following requirements:

- Written in Java.
- Accepts an **API key** for OpenWeatherMap on initialization.
- Accepts a **city name** and returns current weather information for the first city found.
- Stores weather information for requested cities and reuses it if the data is not older than **10 minutes**.
- Stores weather information for **no more than 10 cities** at the same time (LRU cache).
- Supports two modes of operation:
  - **ON_DEMAND** – requests data from the API only when a customer asks for a city.
  - **POLLING** – periodically refreshes data for all stored cities in the background for low‑latency responses.
- Throws a dedicated exception with a clear description in case of failure.
- Prevents creating two SDK objects with the **same API key** and allows deleting an SDK instance.
- Returns data in a **standard JSON structure**:

```json
{
  "weather": {
    "main": "Clouds",
    "description": "scattered clouds"
  },
  "temperature": {
    "temp": 269.6,
    "feels_like": 267.57
  },
  "visibility": 10000,
  "wind": {
    "speed": 1.38
  },
  "datetime": 1675744880,
  "sys": {
    "sunrise": 1675752162,
    "sunset": 1675787560
  },
  "timezone": 3600,
  "name": "Zocca"
}
```

## 1. Requirements

- Java 11 or newer.
- Maven 3.x.
- An API key from [OpenWeatherMap](https://openweathermap.org/api).

## 2. Build

```bash
mvn clean package
```

This will produce a JAR file:

```
target/weather-sdk-1.0.0.jar
```

## 3. Usage

Add the JAR to your project (for example, via `pom.xml` as a local dependency or by copying it to your libs folder).

### Basic example

```java
import com.example.weathersdk.*;

public class Example {
    public static void main(String[] args) throws Exception {
        String apiKey = "YOUR_API_KEY";

        // Create SDK in polling mode (will periodically refresh all cached cities)
        WeatherSdk sdk = WeatherSdkManager.create(apiKey, Mode.POLLING);

        // Request current weather for a city
        WeatherData data = sdk.getCurrentWeather("London");
        System.out.println("City: " + data.getName());
        System.out.println("Temperature: " + data.getTemp());
        System.out.println("Description: " + data.getDescription());

        // Or get JSON in the normalized structure
        String json = sdk.getCurrentWeatherJson("London");
        System.out.println("JSON: " + json);

        // Delete SDK instance when you no longer need it
        WeatherSdkManager.delete(apiKey);
    }
}
```

### Modes of operation

- In **ON_DEMAND** mode the SDK only calls the OpenWeatherMap API when:
  - there is no cached data for the city; or
  - the cached data is older than 10 minutes.

- In **POLLING** mode the SDK starts a background scheduler which periodically refreshes weather data for all cached cities (every 5 minutes by default). This allows fast (zero‑latency) responses from the cache.

### Error handling

All public methods that access the weather API can throw `WeatherSdkException`:

```java
try {
    String json = sdk.getCurrentWeatherJson("InvalidCityName");
} catch (WeatherSdkException e) {
    System.err.println("Failed to get weather: " + e.getMessage());
}
```

## 4. Public API

- `WeatherSdkManager.create(String apiKey, Mode mode)` – creates (or returns an existing) SDK instance for the given key. Two SDK objects with the same key cannot coexist.
- `WeatherSdkManager.delete(String apiKey)` – deletes and shuts down the SDK instance for the given key.
- `WeatherSdk.getCurrentWeather(String city)` – returns a `WeatherData` object.
- `WeatherSdk.getCurrentWeatherJson(String city)` – returns a JSON string in the normalized format.
- `WeatherSdk.shutdown()` – stops background polling (normally called via `WeatherSdkManager.delete`).
- `WeatherData` – simple data object with getters/setters for all fields (temperature, description, wind speed, etc.).
- `WeatherSdkException` – checked exception type thrown on any error.

## 5. Notes

- The SDK uses Java's built‑in `HttpClient` (no external HTTP libraries) and Jackson for JSON processing.
- The cache is an LRU map that automatically removes the oldest city when the limit of 10 cities is exceeded.
- The project is self‑contained and can be zipped and sent as is.
