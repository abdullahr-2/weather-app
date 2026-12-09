package ca.abdullahr2.weather_api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** What the API returns for a saved weather request. */
public record WeatherRequestResponse(
        Long id,
        String locationQuery,
        WeatherResponse.Location location,
        LocalDate startDate,
        LocalDate endDate,
        String notes,
        Summary summary,
        List<Day> temperatures,
        Instant createdAt,
        Instant updatedAt) {

    public record Day(LocalDate date, Double tempMax, Double tempMin,
                      Integer weatherCode, String description, Double precipitation) {}

    /** Quick stats over the range; fields are null if no day had data. */
    public record Summary(Double avgHigh, Double avgLow, Double highest, Double lowest,
                          Double totalPrecipitation, int daysWithData) {}
}
