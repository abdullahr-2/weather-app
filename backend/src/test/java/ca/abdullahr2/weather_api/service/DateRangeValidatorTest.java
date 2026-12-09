package ca.abdullahr2.weather_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** Plain unit tests: no Spring, no database, no network. "Today" is fixed at 2026-12-09. */
class DateRangeValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);
    private final DateRangeValidator validator = new DateRangeValidator(
            Clock.fixed(Instant.parse("2026-12-09T12:00:00Z"), ZoneOffset.UTC));

    @Test
    void acceptsValidPastRange() {
        assertTrue(validator.validate(LocalDate.of(2024, 7, 1), LocalDate.of(2024, 7, 14)).isEmpty());
    }

    @Test
    void acceptsRangeReachingTheLastForecastDay() {
        assertTrue(validator.validate(TODAY, TODAY.plusDays(14)).isEmpty());
    }

    @Test
    void acceptsSingleDay() {
        assertTrue(validator.validate(TODAY, TODAY).isEmpty());
    }

    @Test
    void rejectsStartAfterEnd() {
        Map<String, String> errors = validator.validate(TODAY, TODAY.minusDays(1));
        assertEquals("End date must be on or after the start date", errors.get("endDate"));
    }

    @Test
    void rejectsRangeLongerThanMax() {
        Map<String, String> errors = validator.validate(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 1)); // 32 days
        assertTrue(errors.get("endDate").contains("at most 31 days"));
    }

    @Test
    void acceptsRangeOfExactlyMax() {
        assertTrue(validator.validate(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)).isEmpty());
    }

    @Test
    void rejectsDatesBeforeArchiveStarts() {
        Map<String, String> errors = validator.validate(LocalDate.of(1939, 12, 25), LocalDate.of(1940, 1, 5));
        assertTrue(errors.containsKey("startDate"));
    }

    @Test
    void rejectsEndBeyondForecastHorizon() {
        Map<String, String> errors = validator.validate(TODAY, TODAY.plusDays(15));
        assertTrue(errors.get("endDate").contains("14 days ahead"));
    }

    @Test
    void reportsEveryEndDateProblem() {
        String message = validator.validate(TODAY.minusDays(30), TODAY.plusDays(20)).get("endDate");
        assertTrue(message.contains("at most 31 days"));
        assertTrue(message.contains("14 days ahead"));
    }

    @Test
    void leavesNullDatesToBeanValidation() {
        assertTrue(validator.validate(null, TODAY).isEmpty());
    }
}
