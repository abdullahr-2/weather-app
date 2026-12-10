package ca.abdullahr2.weather_api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Raw Open-Meteo forecast fields used to build travel insights (boxed: any value may be null). */
public record InsightsData(Current current, Daily daily) {

    public record Current(
        @JsonProperty("temperature_2m") Double temperature,
        @JsonProperty("apparent_temperature") Double feelsLike,
        @JsonProperty("relative_humidity_2m") Integer humidity,
        @JsonProperty("wind_speed_10m") Double windSpeed) {}

    public record Daily(
        List<String> time,
        @JsonProperty("uv_index_max") List<Double> uvIndexMax,
        List<String> sunrise,
        List<String> sunset,
        @JsonProperty("daylight_duration") List<Double> daylightSeconds,
        @JsonProperty("precipitation_probability_max") List<Integer> precipChance,
        @JsonProperty("temperature_2m_max") List<Double> tempMax,
        @JsonProperty("temperature_2m_min") List<Double> tempMin,
        @JsonProperty("wind_speed_10m_max") List<Double> windMax) {}
}
