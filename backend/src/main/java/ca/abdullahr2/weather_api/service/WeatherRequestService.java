package ca.abdullahr2.weather_api.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;

import ca.abdullahr2.weather_api.client.OpenMeteoClient;
import ca.abdullahr2.weather_api.dto.DailyRangeResponse;
import ca.abdullahr2.weather_api.dto.WeatherRequestInput;
import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;
import ca.abdullahr2.weather_api.dto.WeatherResponse;
import ca.abdullahr2.weather_api.entity.DailyTemperature;
import ca.abdullahr2.weather_api.entity.WeatherRequest;
import ca.abdullahr2.weather_api.exception.InvalidInputException;
import ca.abdullahr2.weather_api.exception.LocationNotFoundException;
import ca.abdullahr2.weather_api.exception.RecordNotFoundException;
import ca.abdullahr2.weather_api.repository.WeatherRequestRepository;
import lombok.RequiredArgsConstructor;

/**
 * CRUD for saved weather requests (location + date range → daily temperatures).
 *
 * Note: methods deliberately aren't @Transactional as a whole. They call external APIs,
 * and holding a database transaction open while waiting on the network is a bad habit.
 * Each repository call runs in its own short transaction instead.
 */
@Service
@RequiredArgsConstructor
public class WeatherRequestService {

    /** Open-Meteo's forecast API serves up to 92 past days; stay a little inside that. */
    private static final int FORECAST_PAST_DAYS = 90;
    /** The archive lags ~5 days behind today; use the forecast API for the last week. */
    private static final int ARCHIVE_LAG_DAYS = 7;

    private final WeatherRequestRepository repository;
    private final LocationResolver locationResolver;
    private final DateRangeValidator dateRangeValidator;
    private final OpenMeteoClient openMeteo;
    private final Clock clock;

    // ---------- CREATE ----------

    public WeatherRequestResponse create(WeatherRequestInput input) {
        Map<String, String> errors = dateRangeValidator.validate(input.startDate(), input.endDate());
        WeatherResponse.Location location = resolveOrRecordError(input.location(), errors);
        if (!errors.isEmpty()) throw new InvalidInputException(errors);

        // Fetch BEFORE saving: if the weather API fails, nothing half-finished is stored.
        List<DailyTemperature> temps = fetchTemperatures(location, input.startDate(), input.endDate());

        WeatherRequest entity = new WeatherRequest();
        entity.setLocationQuery(input.location().trim());
        applyLocation(entity, location);
        entity.setStartDate(input.startDate());
        entity.setEndDate(input.endDate());
        entity.setNotes(blankToNull(input.notes()));
        entity.setTemperatures(temps);

        return toResponse(repository.saveAndFlush(entity));
    }

    // ---------- READ ----------

    public List<WeatherRequestResponse> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    public WeatherRequestResponse findById(Long id) {
        return toResponse(load(id));
    }

    // ---------- UPDATE ----------

    /**
     * Users can change the location, dates and notes. Temperatures are never edited by hand
     * (that would store made-up weather); they're re-fetched whenever the location or dates
     * change, so the stored data always matches the request.
     */
    public WeatherRequestResponse update(Long id, WeatherRequestInput input) {
        WeatherRequest entity = load(id);

        Map<String, String> errors = dateRangeValidator.validate(input.startDate(), input.endDate());

        boolean locationChanged = !input.location().trim().equalsIgnoreCase(entity.getLocationQuery());
        WeatherResponse.Location newLocation = locationChanged
                ? resolveOrRecordError(input.location(), errors)
                : null;
        if (!errors.isEmpty()) throw new InvalidInputException(errors);

        boolean datesChanged = !input.startDate().equals(entity.getStartDate())
                || !input.endDate().equals(entity.getEndDate());

        if (locationChanged) {
            entity.setLocationQuery(input.location().trim());
            applyLocation(entity, newLocation);
        }
        entity.setStartDate(input.startDate());
        entity.setEndDate(input.endDate());
        entity.setNotes(blankToNull(input.notes()));

        if (locationChanged || datesChanged) {
            WeatherResponse.Location current = new WeatherResponse.Location(entity.getLocationName(),
                    entity.getRegion(), entity.getCountry(), entity.getLatitude(), entity.getLongitude());
            entity.getTemperatures().clear();
            entity.getTemperatures().addAll(fetchTemperatures(current, input.startDate(), input.endDate()));
        }

        return toResponse(repository.saveAndFlush(entity));
    }

    // ---------- DELETE ----------

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new RecordNotFoundException(id);
        repository.deleteById(id); // its temperatures are deleted with it
    }

    // ---------- helpers ----------

    private WeatherRequest load(Long id) {
        return repository.findWithTemperaturesById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

    /** Resolves the location; if it doesn't exist, records a field error instead of throwing. */
    private WeatherResponse.Location resolveOrRecordError(String query, Map<String, String> errors) {
        try {
            return locationResolver.resolve(query);
        } catch (LocationNotFoundException e) {
            errors.put("location", e.getMessage());
            return null;
        }
    }

    private static void applyLocation(WeatherRequest entity, WeatherResponse.Location loc) {
        entity.setLocationName(loc.name());
        entity.setRegion(loc.region());
        entity.setCountry(loc.country());
        entity.setLatitude(loc.latitude());
        entity.setLongitude(loc.longitude());
    }

    /**
     * Picks the right Open-Meteo API for the range:
     *  - recent/future dates (within the last ~90 days) → forecast API, one call
     *  - older dates → archive API, plus the forecast API for the last week if the
     *    range reaches it (the archive lags a few days behind)
     */
    List<DailyTemperature> fetchTemperatures(WeatherResponse.Location loc, LocalDate start, LocalDate end) {
        LocalDate today = LocalDate.now(clock);
        double lat = loc.latitude(), lon = loc.longitude();
        List<DailyTemperature> days = new ArrayList<>();

        if (!start.isBefore(today.minusDays(FORECAST_PAST_DAYS))) {
            days.addAll(toDays(openMeteo.forecastRange(lat, lon, start, end)));
        } else {
            LocalDate split = today.minusDays(ARCHIVE_LAG_DAYS);
            LocalDate archiveEnd = end.isBefore(split) ? end : split.minusDays(1);
            days.addAll(toDays(openMeteo.archiveRange(lat, lon, start, archiveEnd)));
            if (!end.isBefore(split)) {
                days.addAll(toDays(openMeteo.forecastRange(lat, lon, split, end)));
            }
        }
        return days;
    }

    private static List<DailyTemperature> toDays(DailyRangeResponse response) {
        List<DailyTemperature> days = new ArrayList<>();
        if (response == null || response.daily() == null || response.daily().time() == null) return days;
        DailyRangeResponse.Daily d = response.daily();
        for (int i = 0; i < d.time().size(); i++) {
            days.add(new DailyTemperature(LocalDate.parse(d.time().get(i)),
                    at(d.tempMax(), i), at(d.tempMin(), i), at(d.weatherCode(), i), at(d.precipitation(), i)));
        }
        return days;
    }

    private static <T> T at(List<T> list, int i) {
        return list == null || i >= list.size() ? null : list.get(i);
    }

    private WeatherRequestResponse toResponse(WeatherRequest e) {
        List<WeatherRequestResponse.Day> days = e.getTemperatures().stream()
                .map(t -> new WeatherRequestResponse.Day(t.getDate(), t.getTempMax(), t.getTempMin(),
                        t.getWeatherCode(),
                        t.getWeatherCode() == null ? null : WeatherCodes.describe(t.getWeatherCode()),
                        t.getPrecipitation()))
                .toList();

        return new WeatherRequestResponse(e.getId(), e.getLocationQuery(),
                new WeatherResponse.Location(e.getLocationName(), e.getRegion(), e.getCountry(),
                        e.getLatitude(), e.getLongitude()),
                e.getStartDate(), e.getEndDate(), e.getNotes(),
                summarize(days), days, e.getCreatedAt(), e.getUpdatedAt());
    }

    private static WeatherRequestResponse.Summary summarize(List<WeatherRequestResponse.Day> days) {
        List<Double> highs = days.stream().map(WeatherRequestResponse.Day::tempMax).filter(Objects::nonNull).toList();
        List<Double> lows = days.stream().map(WeatherRequestResponse.Day::tempMin).filter(Objects::nonNull).toList();
        List<Double> rain = days.stream().map(WeatherRequestResponse.Day::precipitation).filter(Objects::nonNull).toList();

        return new WeatherRequestResponse.Summary(
                round(highs.stream().mapToDouble(Double::doubleValue).average()),
                round(lows.stream().mapToDouble(Double::doubleValue).average()),
                highs.stream().max(Double::compare).orElse(null),
                lows.stream().min(Double::compare).orElse(null),
                rain.isEmpty() ? null : Math.round(rain.stream().mapToDouble(Double::doubleValue).sum() * 10) / 10.0,
                (int) days.stream().filter(d -> d.tempMax() != null).count());
    }

    private static Double round(java.util.OptionalDouble v) {
        return v.isPresent() ? Math.round(v.getAsDouble() * 10) / 10.0 : null;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
