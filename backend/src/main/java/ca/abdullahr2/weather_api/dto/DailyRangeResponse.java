package ca.abdullahr2.weather_api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Daily data for a date range, from either Open-Meteo's forecast or archive API
 * (both return the same shape). Values are boxed (Integer/Double) because the archive
 * can return null for days it doesn't have yet.
 */
public record DailyRangeResponse(Daily daily) {

    public record Daily(List<String> time,
        @JsonProperty("weather_code") List<Integer> weatherCode,
        @JsonProperty("temperature_2m_max") List<Double> tempMax,
        @JsonProperty("temperature_2m_min") List<Double> tempMin,
        @JsonProperty("precipitation_sum") List<Double> precipitation) {}
}
