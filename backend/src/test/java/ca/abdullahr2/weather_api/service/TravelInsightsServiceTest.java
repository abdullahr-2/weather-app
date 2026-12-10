package ca.abdullahr2.weather_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.abdullahr2.weather_api.dto.InsightsResponse.Insight;

/** The insight rules are pure functions, so they're tested without Spring or the network. */
class TravelInsightsServiceTest {

    @Test
    void uvLevelsFollowWhoScale() {
        assertEquals("good", TravelInsightsService.uv(1.4).level());
        assertEquals("moderate", TravelInsightsService.uv(4.0).level());
        assertTrue(TravelInsightsService.uv(7.0).value().contains("High"));
        assertTrue(TravelInsightsService.uv(11.2).value().contains("Extreme"));
        assertNull(TravelInsightsService.uv(null));
    }

    @Test
    void aqiLevelsFollowEpaScale() {
        assertEquals("good", TravelInsightsService.aqi(42, 8.0).level());
        assertEquals("moderate", TravelInsightsService.aqi(75, null).level());
        assertTrue(TravelInsightsService.aqi(120, null).value().contains("sensitive"));
    }

    @Test
    void rainListsLikelyDays() {
        Insight i = TravelInsightsService.rain(
                List.of("2026-12-09", "2026-12-10", "2026-12-11", "2026-12-12", "2026-12-13"),
                List.of(10, 80, 20, 60, 5));
        assertEquals("Likely: tomorrow, Sat", i.value()); // 2026-12-12 is a Saturday
        assertEquals("moderate", i.level());
    }

    @Test
    void rainSaysDryWhenChancesAreLow() {
        Insight i = TravelInsightsService.rain(List.of("2026-12-09", "2026-12-10"), List.of(5, 10));
        assertEquals("good", i.level());
        assertTrue(i.advice().contains("no umbrella"));
    }

    @Test
    void feelsLikeExplainsWindChill() {
        Insight i = TravelInsightsService.feelsLike(2.0, -4.0, 25.0, 50);
        assertEquals("warning", i.level());
        assertTrue(i.advice().contains("6° colder"));
        assertTrue(i.advice().contains("wind chill"));
    }

    @Test
    void neverPrintsNegativeZero() {
        assertEquals("Feels -4°C (actual 0°C)", TravelInsightsService.feelsLike(-0.3, -4.2, 20.0, 80).value());
    }

    @Test
    void feelsLikeSameWhenClose() {
        assertEquals("good", TravelInsightsService.feelsLike(20.0, 21.0, 5.0, 40).level());
    }

    @Test
    void daylightHandlesPolarNightAndShortDays() {
        assertTrue(TravelInsightsService.daylight(0.0, null, null).value().contains("Polar night"));
        Insight shortDay = TravelInsightsService.daylight(9 * 3600.0, "2026-12-09T07:37", "2026-12-09T16:37");
        assertEquals("9h 0m (sunrise 07:37, sunset 16:37)", shortDay.value());
        assertEquals("moderate", shortDay.level());
    }

    @Test
    void daylightRoundsUpToTheNextHour() {
        // 8h 59m 45s used to show as "8h 60m"
        assertEquals("9h 0m", TravelInsightsService.daylight(9 * 3600.0 - 15, null, null).value());
        // 8h 59m 29s rounds down
        assertEquals("8h 59m", TravelInsightsService.daylight(9 * 3600.0 - 31, null, null).value());
    }

    @Test
    void packingSuggestsWinterGearAndLayers() {
        Insight i = TravelInsightsService.packing(List.of(8.0, 12.0), List.of(-3.0, 1.0));
        assertTrue(i.advice().contains("winter coat"));
        assertTrue(i.advice().contains("layers")); // 12 - 1 = 11° swing
    }

    @Test
    void windOnlyShownWhenStrong() {
        assertNull(TravelInsightsService.wind(List.of("2026-12-09"), List.of(20.0)));
        assertEquals("warning", TravelInsightsService.wind(List.of("2026-12-09"), List.of(65.0)).level());
    }
}
