package ca.abdullahr2.weather_api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import ca.abdullahr2.weather_api.client.OpenMeteoClient;
import ca.abdullahr2.weather_api.dto.AirQualityResponse;
import ca.abdullahr2.weather_api.dto.InsightsData;
import ca.abdullahr2.weather_api.dto.InsightsResponse;
import ca.abdullahr2.weather_api.dto.InsightsResponse.Insight;
import lombok.RequiredArgsConstructor;

/**
 * "Things a traveller might not think to check": UV, air quality, rain over the coming days,
 * wind chill / humidity, daylight hours, what to pack, and strong wind.
 *
 * Each rule is a small, pure static method (numbers in → Insight out) so it's easy to test.
 * Thresholds follow the WHO UV index and US EPA AQI categories.
 */
@Service
@RequiredArgsConstructor
public class TravelInsightsService {

    private static final Logger log = LoggerFactory.getLogger(TravelInsightsService.class);

    static final String GOOD = "good", MODERATE = "moderate", WARNING = "warning";

    private final OpenMeteoClient openMeteo;

    public InsightsResponse getInsights(double lat, double lon) {
        InsightsData data = openMeteo.insightsData(lat, lon); // failure → 502 via the global handler
        List<Insight> insights = new ArrayList<>();

        InsightsData.Daily d = data.daily();
        InsightsData.Current c = data.current();

        add(insights, uv(first(d.uvIndexMax())));
        add(insights, airQuality(lat, lon));
        add(insights, rain(d.time(), d.precipChance()));
        if (c != null) add(insights, feelsLike(c.temperature(), c.feelsLike(), c.windSpeed(), c.humidity()));
        add(insights, daylight(first(d.daylightSeconds()), first(d.sunrise()), first(d.sunset())));
        add(insights, packing(d.tempMax(), d.tempMin()));
        add(insights, wind(d.time(), d.windMax()));

        return new InsightsResponse(insights);
    }

    /** Air quality is a separate API: if it's down, skip this card instead of failing everything. */
    private Insight airQuality(double lat, double lon) {
        try {
            AirQualityResponse aq = openMeteo.airQuality(lat, lon);
            return aq == null || aq.current() == null ? null : aqi(aq.current().usAqi(), aq.current().pm25());
        } catch (RestClientException e) {
            log.warn("Air quality lookup failed: {}", e.getMessage());
            return null;
        }
    }

    // ---------------- rules ----------------

    static Insight uv(Double uvMax) {
        if (uvMax == null) return null;
        long uv = Math.round(uvMax);
        if (uv <= 2) return new Insight("uv", "😎", "UV index today", "UV " + uv + " · Low", GOOD,
                "Minimal sun risk. Sunglasses are enough on bright days.");
        if (uv <= 5) return new Insight("uv", "🧴", "UV index today", "UV " + uv + " · Moderate", MODERATE,
                "Use SPF 30+ sunscreen if you're outside for more than an hour around midday.");
        if (uv <= 7) return new Insight("uv", "🧴", "UV index today", "UV " + uv + " · High", WARNING,
                "Sunscreen, a hat and sunglasses. Seek shade between 11am and 3pm.");
        if (uv <= 10) return new Insight("uv", "⚠️", "UV index today", "UV " + uv + " · Very high", WARNING,
                "Unprotected skin can burn in under 20 minutes. Avoid the midday sun.");
        return new Insight("uv", "⚠️", "UV index today", "UV " + uv + " · Extreme", WARNING,
                "Skin can burn within minutes. Stay in shade around midday and cover up.");
    }

    static Insight aqi(Integer aqi, Double pm25) {
        if (aqi == null) return null;
        String pm = pm25 == null ? "" : String.format(Locale.ROOT, " (PM2.5 %.0f µg/m³)", pm25);
        if (aqi <= 50) return new Insight("aqi", "🌿", "Air quality", "AQI " + aqi + " · Good", GOOD,
                "Air is clean: great for outdoor activities" + pm + ".");
        if (aqi <= 100) return new Insight("aqi", "🌫️", "Air quality", "AQI " + aqi + " · Moderate", MODERATE,
                "Fine for most people; unusually sensitive people may want to limit long outdoor exertion" + pm + ".");
        if (aqi <= 150) return new Insight("aqi", "😷", "Air quality", "AQI " + aqi + " · Unhealthy for sensitive groups", WARNING,
                "People with asthma, heart conditions, children and older adults should reduce outdoor exertion" + pm + ".");
        if (aqi <= 200) return new Insight("aqi", "😷", "Air quality", "AQI " + aqi + " · Unhealthy", WARNING,
                "Everyone should limit prolonged outdoor exertion; consider a mask" + pm + ".");
        return new Insight("aqi", "☣️", "Air quality", "AQI " + aqi + " · Very unhealthy", WARNING,
                "Avoid outdoor activity and keep windows closed" + pm + ".");
    }

    static Insight rain(List<String> dates, List<Integer> chances) {
        if (dates == null || chances == null || chances.isEmpty()) return null;
        List<String> rainyDays = new ArrayList<>();
        int max = 0;
        for (int i = 0; i < Math.min(dates.size(), chances.size()); i++) {
            Integer p = chances.get(i);
            if (p == null) continue;
            max = Math.max(max, p);
            if (p >= 50) rainyDays.add(dayName(dates.get(i), i));
        }
        int days = Math.min(dates.size(), chances.size());
        if (rainyDays.isEmpty()) {
            return new Insight("rain", "☀️", "Rain over the next " + days + " days", "Max " + max + "% chance", GOOD,
                    max >= 30 ? "Mostly dry, but a light jacket is handy for passing showers."
                              : "Low chance of rain: no umbrella needed.");
        }
        return new Insight("rain", "☔", "Rain over the next " + days + " days",
                "Likely: " + String.join(", ", rainyDays), rainyDays.size() >= 3 ? WARNING : MODERATE,
                "Pack an umbrella or rain jacket" + (rainyDays.size() >= 3
                        ? " and plan some indoor activities." : " and schedule outdoor activities around those days."));
    }

    static Insight feelsLike(Double actual, Double feels, Double wind, Integer humidity) {
        if (actual == null || feels == null) return null;
        long diff = Math.round(feels - actual);
        // Math.round avoids printing "-0" for values like -0.3.
        String value = "Feels " + Math.round(feels) + "°C (actual " + Math.round(actual) + "°C)";
        if (diff <= -3) {
            return new Insight("feels", "🥶", "Feels-like temperature", value, WARNING,
                    "It feels " + -diff + "° colder than the thermometer says"
                            + (wind != null && wind >= 15 ? " because of wind chill" : "") + ". Dress for the feels-like number.");
        }
        if (diff >= 3) {
            return new Insight("feels", "🥵", "Feels-like temperature", value, WARNING,
                    "It feels " + diff + "° warmer"
                            + (humidity != null && humidity >= 60 ? " because of humidity" : "")
                            + ". Drink extra water and take breaks in the shade.");
        }
        return new Insight("feels", "🌡️", "Feels-like temperature", value, GOOD,
                "Feels about the same as the actual temperature.");
    }

    static Insight daylight(Double seconds, String sunrise, String sunset) {
        if (seconds == null) return null;
        double hours = seconds / 3600;
        // Round to whole minutes before splitting, so 8h 59m 45s becomes "9h 0m" and not "8h 60m".
        long minutes = Math.round(seconds / 60);
        String duration = minutes / 60 + "h " + minutes % 60 + "m";
        String times = sunrise != null && sunset != null ? " (sunrise " + time(sunrise) + ", sunset " + time(sunset) + ")" : "";
        if (hours < 0.1) return new Insight("daylight", "🌑", "Daylight today", "Polar night", WARNING,
                "The sun doesn't rise today. Plan around artificial light and the cold.");
        if (hours > 23.9) return new Insight("daylight", "🌞", "Daylight today", "Midnight sun", MODERATE,
                "The sun doesn't set today. An eye mask helps with sleep.");
        if (hours < 10) return new Insight("daylight", "🌅", "Daylight today", duration + times, MODERATE,
                "Short days: start sightseeing early so you're not caught out after dark.");
        return new Insight("daylight", "🌅", "Daylight today", duration + times, GOOD,
                "Plenty of daylight for exploring.");
    }

    static Insight packing(List<Double> highs, List<Double> lows) {
        double max = maxOf(highs), min = minOf(lows);
        if (Double.isNaN(max) || Double.isNaN(min)) return null;
        List<String> items = new ArrayList<>();
        if (min <= 0) items.add("a warm winter coat, hat and gloves");
        else if (min <= 10) items.add("a warm jacket");
        else if (min <= 16) items.add("a light jacket or sweater for evenings");
        if (max >= 28) items.add("light, breathable clothes and a refillable water bottle");
        else if (max >= 22) items.add("t-shirts for the warmer afternoons");

        double biggestSwing = 0;
        for (int i = 0; i < Math.min(highs.size(), lows.size()); i++) {
            if (highs.get(i) != null && lows.get(i) != null) biggestSwing = Math.max(biggestSwing, highs.get(i) - lows.get(i));
        }
        if (biggestSwing >= 10) items.add("layers: days and nights differ by up to " + Math.round(biggestSwing) + "°");
        if (items.isEmpty()) items.add("comfortable everyday clothes");

        String range = Math.round(min) + "°C to " + Math.round(max) + "°C";
        return new Insight("packing", "🎒", "What to pack", range, GOOD, "Bring " + String.join("; ", items) + ".");
    }

    static Insight wind(List<String> dates, List<Double> windMax) {
        if (dates == null || windMax == null) return null;
        List<String> windy = new ArrayList<>();
        double max = 0;
        for (int i = 0; i < Math.min(dates.size(), windMax.size()); i++) {
            Double w = windMax.get(i);
            if (w == null) continue;
            max = Math.max(max, w);
            if (w >= 40) windy.add(dayName(dates.get(i), i));
        }
        if (windy.isEmpty()) return null; // only worth a card when it's actually windy
        return new Insight("wind", "💨", "Strong wind", "Up to " + Math.round(max) + " km/h",
                max >= 60 ? WARNING : MODERATE,
                "Windy on " + String.join(", ", windy) + ". Umbrellas may be useless; ferries and flights can be delayed.");
    }

    // ---------------- helpers ----------------

    private static void add(List<Insight> list, Insight insight) {
        if (insight != null) list.add(insight);
    }

    private static <T> T first(List<T> list) {
        return list == null || list.isEmpty() ? null : list.get(0);
    }

    private static String dayName(String isoDate, int index) {
        if (index == 0) return "today";
        if (index == 1) return "tomorrow";
        return LocalDate.parse(isoDate).getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }

    /** "2026-12-09T07:37" (already in the location's local time) → "07:37". */
    private static String time(String isoDateTime) {
        return LocalDateTime.parse(isoDateTime).toLocalTime().toString();
    }

    private static double maxOf(List<Double> values) {
        return values == null ? Double.NaN
                : values.stream().filter(Objects::nonNull).mapToDouble(Double::doubleValue).max().orElse(Double.NaN);
    }

    private static double minOf(List<Double> values) {
        return values == null ? Double.NaN
                : values.stream().filter(Objects::nonNull).mapToDouble(Double::doubleValue).min().orElse(Double.NaN);
    }
}
