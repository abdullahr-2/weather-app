package ca.abdullahr2.weather_api.exception;

import java.util.Map;

import lombok.Getter;

/** Input that is well-formed but doesn't make sense (bad date range, unknown location). */
@Getter
public class InvalidInputException extends RuntimeException {

    /** field name → message, e.g. "endDate" → "End date must be on or after the start date". */
    private final Map<String, String> errors;

    public InvalidInputException(Map<String, String> errors) {
        super("Some fields are invalid: " + errors);
        this.errors = Map.copyOf(errors);
    }
}
