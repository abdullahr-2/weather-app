package ca.abdullahr2.weather_api.dto;

import java.util.List;

/** Travel insights: plain-language advice derived from the forecast and air quality. */
public record InsightsResponse(List<Insight> insights) {

    /**
     * @param id     stable key for the frontend, e.g. "uv"
     * @param level  "good", "moderate" or "warning": drives the card colour
     * @param value  the headline number/text, e.g. "UV 7 · High"
     * @param advice what to actually do about it
     */
    public record Insight(String id, String icon, String title, String value, String level, String advice) {}
}
