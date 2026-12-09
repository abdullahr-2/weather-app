package ca.abdullahr2.weather_api.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * Checks that a date range makes sense AND that Open-Meteo actually has data for it.
 * Returns field → message, so the frontend can show each error next to the right input.
 */
@Component
@RequiredArgsConstructor
public class DateRangeValidator {

    /** Open-Meteo's historical archive starts here. */
    public static final LocalDate EARLIEST = LocalDate.of(1940, 1, 1);
    /** Forecasts go ~16 days ahead; 14 leaves margin for users in other time zones. */
    public static final int MAX_DAYS_AHEAD = 14;
    /** Keeps requests (and the stored data) to a sensible size, e.g. a trip of up to a month. */
    public static final int MAX_RANGE_DAYS = 31;

    /** Injected so tests can pretend "today" is a fixed date. */
    private final Clock clock;

    public Map<String, String> validate(LocalDate start, LocalDate end) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (start == null || end == null) return errors; // @NotNull already reports these

        LocalDate latest = LocalDate.now(clock).plusDays(MAX_DAYS_AHEAD);

        if (start.isBefore(EARLIEST)) {
            errors.put("startDate", "Weather data is only available from " + EARLIEST + " onwards");
        }

        // Several problems can apply to endDate; collect them all instead of keeping only one.
        List<String> endProblems = new ArrayList<>();
        if (start.isAfter(end)) {
            endProblems.add("End date must be on or after the start date");
        } else {
            long days = ChronoUnit.DAYS.between(start, end) + 1; // inclusive
            if (days > MAX_RANGE_DAYS) {
                endProblems.add("Date range can be at most " + MAX_RANGE_DAYS + " days (you chose " + days + ")");
            }
        }
        if (end.isAfter(latest)) {
            endProblems.add("Forecasts are only available up to " + MAX_DAYS_AHEAD
                    + " days ahead (until " + latest + ")");
        }
        if (!endProblems.isEmpty()) {
            errors.put("endDate", String.join(". ", endProblems));
        }
        return errors;
    }
}
