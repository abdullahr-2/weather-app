package ca.abdullahr2.weather_api.client;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ca.abdullahr2.weather_api.dto.ForecastResponse;
import ca.abdullahr2.weather_api.dto.GeocodingResponse;

@Component
public class OpenMeteoClient {
    private final RestClient geo = RestClient.create("https://geocoding-api.open-meteo.com/v1");
    private final RestClient wx  = RestClient.create("https://api.open-meteo.com/v1");

    public Optional<GeocodingResponse.Result> geocode(String name) {
        GeocodingResponse r = geo.get()
            .uri(u -> u.path("/search").queryParam("name", name)
                       .queryParam("count", 1).queryParam("language", "en").build())
            .retrieve().body(GeocodingResponse.class);
        return (r == null || r.results() == null || r.results().isEmpty())
            ? Optional.empty() : Optional.of(r.results().get(0));
    }

    public ForecastResponse forecast(double lat, double lon) {
        return wx.get()
            .uri(u -> u.path("/forecast")
                .queryParam("latitude", lat).queryParam("longitude", lon)
                .queryParam("current", "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day")
                .queryParam("daily", "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max")
                .queryParam("timezone", "auto").queryParam("forecast_days", 5).build())
            .retrieve().body(ForecastResponse.class);
    }
}