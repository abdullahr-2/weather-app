package ca.abdullahr2.weather_api.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A saved request: what the user asked for (location text + date range + notes), the place
 * it resolved to, and the daily temperatures fetched for that range.
 */
@Entity
@Table(name = "weather_request")
@Getter
@Setter
@NoArgsConstructor
public class WeatherRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Exactly what the user typed, e.g. "eiffel tower" or "M5V 3L9". */
    @Column(nullable = false, length = 200)
    private String locationQuery;

    /** The place that text resolved to (validated against the geocoders). */
    @Column(nullable = false)
    private String locationName;
    private String region;
    private String country;
    private double latitude;
    private double longitude;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(length = 500)
    private String notes;

    @ElementCollection
    @CollectionTable(name = "weather_request_temperatures",
                     joinColumns = @JoinColumn(name = "request_id"))
    @OrderBy("date ASC")
    private List<DailyTemperature> temperatures = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
