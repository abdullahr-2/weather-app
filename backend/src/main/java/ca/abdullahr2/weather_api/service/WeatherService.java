package ca.abdullahr2.weather_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import ca.abdullahr2.weather_api.client.OpenMeteoClient;
import ca.abdullahr2.weather_api.dto.ForecastResponse;
import ca.abdullahr2.weather_api.dto.GeocodingResponse;
import ca.abdullahr2.weather_api.dto.WeatherResponse;
import ca.abdullahr2.weather_api.exception.LocationNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WeatherService {

    /** Matches "lat,lon", e.g. "43.65,-79.38" or "43.65, -79.38". */
    private static final Pattern COORDINATES =
            Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*$");

    private final OpenMeteoClient client;

    public WeatherResponse getWeather(String query) {
        WeatherResponse.Location location = resolveLocation(query.trim());
        ForecastResponse forecast = client.forecast(location.latitude(), location.longitude());
        return new WeatherResponse(location, mapCurrent(forecast.current()), mapDaily(forecast.daily()));
    }

    /** Turns the user's text into a place with coordinates, or throws LocationNotFoundException. */
    WeatherResponse.Location resolveLocation(String query) {
        // 1. GPS coordinates: no geocoding needed (also used by "Use my location").
        Matcher m = COORDINATES.matcher(query);
        if (m.matches()) {
            double lat = Double.parseDouble(m.group(1));
            double lon = Double.parseDouble(m.group(2));
            if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
                throw new LocationNotFoundException(query);
            }
            return new WeatherResponse.Location(
                    String.format("%.4f, %.4f", lat, lon), null, null, lat, lon);
        }

        // 2. A place name. Open-Meteo's geocoder doesn't understand "City, Country",
        //    so if the full text fails, retry with just the part before the first comma.
        GeocodingResponse.Result result = client.geocode(query)
                .or(() -> query.contains(",")
                        ? client.geocode(query.substring(0, query.indexOf(',')).trim())
                        : java.util.Optional.empty())
                .orElseThrow(() -> new LocationNotFoundException(query));

        return new WeatherResponse.Location(result.name(), result.admin1(), result.country(),
                result.latitude(), result.longitude());
    }

    private WeatherResponse.Current mapCurrent(ForecastResponse.Current c) {
        return new WeatherResponse.Current(c.time(), c.temperature(), c.feelsLike(),
                c.humidity(), c.windSpeed(), c.weatherCode(),
                WeatherCodes.describe(c.weatherCode()), c.isDay() == 1);
    }

    /** Open-Meteo returns daily data as parallel arrays; zip them into one object per day. */
    private List<WeatherResponse.DailyForecast> mapDaily(ForecastResponse.Daily d) {
        List<WeatherResponse.DailyForecast> days = new ArrayList<>();
        for (int i = 0; i < d.time().size(); i++) {
            int code = d.weatherCode().get(i);
            days.add(new WeatherResponse.DailyForecast(
                    d.time().get(i), code, WeatherCodes.describe(code),
                    d.tempMax().get(i), d.tempMin().get(i),
                    d.precipChance() == null ? null : d.precipChance().get(i)));
        }
        return days;
    }
}
