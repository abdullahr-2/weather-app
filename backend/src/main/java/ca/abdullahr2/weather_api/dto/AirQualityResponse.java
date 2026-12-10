package ca.abdullahr2.weather_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Open-Meteo air-quality API, current values only. */
public record AirQualityResponse(Current current) {

    public record Current(
        @JsonProperty("us_aqi") Integer usAqi,
        @JsonProperty("pm2_5") Double pm25,
        Double pm10) {}
}
