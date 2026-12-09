package ca.abdullahr2.weather_api.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One day of weather inside a WeatherRequest. @Embeddable means it has no identity of its
 * own: it lives in a child table (weather_request_temperatures) and is always loaded,
 * saved and deleted together with its parent request.
 *
 * Values are nullable because the archive may not have data for the most recent days yet.
 */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DailyTemperature {

    // "date" and "day" are both reserved words in SQL (H2 rejects them), so name the column explicitly.
    @Column(name = "weather_date", nullable = false)
    private LocalDate date;

    private Double tempMax;
    private Double tempMin;
    private Integer weatherCode;
    private Double precipitation; // mm
}
