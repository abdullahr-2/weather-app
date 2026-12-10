package ca.abdullahr2.weather_api.client;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ca.abdullahr2.weather_api.dto.AirQualityResponse;
import ca.abdullahr2.weather_api.dto.DailyRangeResponse;
import ca.abdullahr2.weather_api.dto.InsightsData;
import ca.abdullahr2.weather_api.dto.ForecastResponse;
import ca.abdullahr2.weather_api.dto.GeocodingResponse;

@Component
public class OpenMeteoClient {
    private final RestClient geo = RestClient.create("https://geocoding-api.open-meteo.com/v1");
    private final RestClient wx  = RestClient.create("https://api.open-meteo.com/v1");
    private final RestClient archive = RestClient.create("https://archive-api.open-meteo.com/v1");
    private final RestClient airQuality = RestClient.create("https://air-quality-api.open-meteo.com/v1");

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

    /** Extra forecast fields for travel insights (UV, daylight, rain chance, wind). */
    public InsightsData insightsData(double lat, double lon) {
        return wx.get()
            .uri(u -> u.path("/forecast")
                .queryParam("latitude", lat).queryParam("longitude", lon)
                .queryParam("current", "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m")
                .queryParam("daily", "uv_index_max,sunrise,sunset,daylight_duration,precipitation_probability_max,"
                        + "temperature_2m_max,temperature_2m_min,wind_speed_10m_max")
                .queryParam("timezone", "auto").queryParam("forecast_days", 5).build())
            .retrieve().body(InsightsData.class);
    }

    /** Current air quality (US AQI scale) from Open-Meteo's free air-quality API. */
    public AirQualityResponse airQuality(double lat, double lon) {
        return airQuality.get()
            .uri(u -> u.path("/air-quality")
                .queryParam("latitude", lat).queryParam("longitude", lon)
                .queryParam("current", "us_aqi,pm2_5,pm10")
                .queryParam("timezone", "auto").build())
            .retrieve().body(AirQualityResponse.class);
    }

    private static final String DAILY_RANGE_FIELDS =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum";

    /** Daily data for recent/future dates (Open-Meteo allows ~92 days back to ~16 days ahead). */
    public DailyRangeResponse forecastRange(double lat, double lon, LocalDate start, LocalDate end) {
        return dailyRange(wx, "/forecast", lat, lon, start, end);
    }

    /** Daily data for historical dates (1940 onwards, available about 5 days after the fact). */
    public DailyRangeResponse archiveRange(double lat, double lon, LocalDate start, LocalDate end) {
        return dailyRange(archive, "/archive", lat, lon, start, end);
    }

    private DailyRangeResponse dailyRange(RestClient api, String path, double lat, double lon,
                                          LocalDate start, LocalDate end) {
        return api.get()
            .uri(u -> u.path(path)
                .queryParam("latitude", lat).queryParam("longitude", lon)
                .queryParam("start_date", start).queryParam("end_date", end)
                .queryParam("daily", DAILY_RANGE_FIELDS)
                .queryParam("timezone", "auto").build())
            .retrieve().body(DailyRangeResponse.class);
    }
}