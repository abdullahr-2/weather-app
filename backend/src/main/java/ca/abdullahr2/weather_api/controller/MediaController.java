package ca.abdullahr2.weather_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ca.abdullahr2.weather_api.client.YouTubeClient;
import ca.abdullahr2.weather_api.dto.VideoResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/** Extra content about a place, from outside APIs. */
@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {

    private final YouTubeClient youTube;

    /**
     * GET /api/media/videos?location=Paris, France → travel videos about the place.
     * 503 if YouTube isn't configured (no API key) or is over quota.
     */
    @GetMapping("/videos")
    public List<VideoResult> videos(@RequestParam
            @NotBlank(message = "Please provide a location")
            @Size(max = 200, message = "Location must be at most 200 characters") String location) {
        return youTube.search(location.trim() + " travel guide", 6);
    }
}
