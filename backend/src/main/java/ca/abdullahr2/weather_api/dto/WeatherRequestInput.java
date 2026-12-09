package ca.abdullahr2.weather_api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body for POST /api/requests (create) and PUT /api/requests/{id} (update).
 * These annotations check the basic shape; rules that need more context (date limits,
 * whether the location exists) live in the service.
 *
 * Dates use ISO format: "2026-12-24".
 */
public record WeatherRequestInput(
        @NotBlank(message = "Please enter a location")
        @Size(max = 200, message = "Location must be at most 200 characters")
        String location,

        @NotNull(message = "Please choose a start date")
        LocalDate startDate,

        @NotNull(message = "Please choose an end date")
        LocalDate endDate,

        @Size(max = 500, message = "Notes must be at most 500 characters")
        String notes) {}
