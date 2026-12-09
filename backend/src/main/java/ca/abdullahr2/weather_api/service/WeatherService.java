package ca.abdullahr2.weather_api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ca.abdullahr2.weather_api.client.OpenMeteoClient;
import ca.abdullahr2.weather_api.dto.ForecastResponse;
import ca.abdullahr2.weather_api.dto.WeatherResponse;
import lombok.RequiredArgsConstructor;

/** Live weather: current conditions + 5-day forecast for a location search. */
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final OpenMeteoClient client;
    private final LocationResolver locationResolver;

    public WeatherResponse getWeather(String query) {
        WeatherResponse.Location location = locationResolver.resolve(query);
        ForecastResponse forecast = client.forecast(location.latitude(), location.longitude());
        return new WeatherResponse(location, mapCurrent(forecast.current()), mapDaily(forecast.daily()));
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
