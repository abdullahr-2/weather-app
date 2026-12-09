package ca.abdullahr2.weather_api.dto;

import java.util.List;

/**
 * The shape OUR API returns to the frontend. Kept separate from Open-Meteo's
 * JSON so the frontend never depends on a third-party format.
 */
public record WeatherResponse(Location location, Current current, List<DailyForecast> daily) {

    public record Location(String name, String region, String country,
                           double latitude, double longitude) {}

    public record Current(String time, double temperature, double feelsLike,
                          int humidity, double windSpeed, int weatherCode,
                          String description, boolean isDay) {}

    public record DailyForecast(String date, int weatherCode, String description,
                                double tempMax, double tempMin, Integer precipChance) {}
}
