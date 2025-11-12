package com.example.weathersdk;

/**
 * A simple data object representing normalized weather information.
 *
 * This class matches the JSON structure described in the task:
 *
 * {
 *   "weather": { "main": "...", "description": "..." },
 *   "temperature": { "temp": ..., "feels_like": ... },
 *   "visibility": ...,
 *   "wind": { "speed": ... },
 *   "datetime": ...,
 *   "sys": { "sunrise": ..., "sunset": ... },
 *   "timezone": ...,
 *   "name": "..."
 * }
 */
public class WeatherData {

    // weather
    private String main;
    private String description;

    // temperature
    private double temp;
    private double feelsLike;

    // visibility
    private int visibility;

    // wind
    private double windSpeed;

    // datetime and sys
    private long datetime;
    private long sunrise;
    private long sunset;

    private int timezone;
    private String name;

    public String getMain() {
        return main;
    }

    public void setMain(String main) {
        this.main = main;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getTemp() {
        return temp;
    }

    public void setTemp(double temp) {
        this.temp = temp;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public void setFeelsLike(double feelsLike) {
        this.feelsLike = feelsLike;
    }

    public int getVisibility() {
        return visibility;
    }

    public void setVisibility(int visibility) {
        this.visibility = visibility;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public long getDatetime() {
        return datetime;
    }

    public void setDatetime(long datetime) {
        this.datetime = datetime;
    }

    public long getSunrise() {
        return sunrise;
    }

    public void setSunrise(long sunrise) {
        this.sunrise = sunrise;
    }

    public long getSunset() {
        return sunset;
    }

    public void setSunset(long sunset) {
        this.sunset = sunset;
    }

    public int getTimezone() {
        return timezone;
    }

    public void setTimezone(int timezone) {
        this.timezone = timezone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "WeatherData{" +
                "main='" + main + '\'' +
                ", description='" + description + '\'' +
                ", temp=" + temp +
                ", feelsLike=" + feelsLike +
                ", visibility=" + visibility +
                ", windSpeed=" + windSpeed +
                ", datetime=" + datetime +
                ", sunrise=" + sunrise +
                ", sunset=" + sunset +
                ", timezone=" + timezone +
                ", name='" + name + '\'' +
                '}';
    }
}
