package com.example.weathersdk.example;

import com.example.weathersdk.*;

/**
 * Simple console example showing how to use the SDK.
 *
 * To run:
 * 1. Build the project with Maven:
 *    mvn clean package
 * 2. Run with your API key:
 *    java -cp target/weather-sdk-1.0.0.jar com.example.weathersdk.example.ExampleUsage YOUR_API_KEY London
 */
public class ExampleUsage {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: ExampleUsage <API_KEY> <CITY_NAME>");
            return;
        }

        String apiKey = args[0];
        String city = args[1];

        WeatherSdk sdk = WeatherSdkManager.create(apiKey, Mode.POLLING);

        try {
            WeatherData data = sdk.getCurrentWeather(city);
            System.out.println("City: " + data.getName());
            System.out.println("Main: " + data.getMain());
            System.out.println("Description: " + data.getDescription());
            System.out.println("Temp: " + data.getTemp());
            System.out.println("Feels like: " + data.getFeelsLike());
            System.out.println("Wind speed: " + data.getWindSpeed());

            String json = sdk.getCurrentWeatherJson(city);
            System.out.println("JSON response:");
            System.out.println(json);
        } catch (WeatherSdkException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            WeatherSdkManager.delete(apiKey);
        }
    }
}
