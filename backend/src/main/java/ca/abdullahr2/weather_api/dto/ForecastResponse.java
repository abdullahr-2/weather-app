package ca.abdullahr2.weather_api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ForecastResponse(Current current, Daily daily) {
    public record Current(String time,
        @JsonProperty("temperature_2m") double temperature,
        @JsonProperty("apparent_temperature") double feelsLike,
        @JsonProperty("relative_humidity_2m") int humidity,
        @JsonProperty("wind_speed_10m") double windSpeed,
        @JsonProperty("weather_code") int weatherCode,
        @JsonProperty("is_day") int isDay) {

        }
    
    public record Daily(List<String> time,
        @JsonProperty("weather_code") List<Integer> weatherCode,
        @JsonProperty("temperature_2m_max") List<Double> tempMax,
        @JsonProperty("temperature_2m_min") List<Double> tempMin,
        @JsonProperty("precipitation_probability_max") List<Integer> precipChance) {
            
        }
    
}
