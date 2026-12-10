package ca.abdullahr2.weather_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ca.abdullahr2.weather_api.dto.WeatherResponse;
import ca.abdullahr2.weather_api.service.WeatherService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService service;

    /** GET /api/weather?q=Toronto  or  /api/weather?q=43.65,-79.38 */
    @GetMapping
    public WeatherResponse getWeather(@RequestParam @NotBlank(message = "Please enter a location to search for") String q) {
        return service.getWeather(q);
    }
}
