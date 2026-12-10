package ca.abdullahr2.weather_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ca.abdullahr2.weather_api.dto.InsightsResponse;
import ca.abdullahr2.weather_api.service.TravelInsightsService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightsController {

    private final TravelInsightsService service;

    /**
     * GET /api/insights?lat=43.65&lon=-79.38 → travel advice for that point.
     * Takes coordinates (the frontend already has them from /api/weather), so no re-geocoding.
     */
    @GetMapping
    public InsightsResponse insights(
            @RequestParam
            @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
            @DecimalMax(value = "90", message = "Latitude must be between -90 and 90") double lat,
            @RequestParam
            @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
            @DecimalMax(value = "180", message = "Longitude must be between -180 and 180") double lon) {
        return service.getInsights(lat, lon);
    }
}
