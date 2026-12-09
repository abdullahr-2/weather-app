package ca.abdullahr2.weather_api.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import ca.abdullahr2.weather_api.dto.NominatimResult;

/**
 * Fallback geocoder using OpenStreetMap's Nominatim, for things Open-Meteo's
 * geocoder can't find: landmarks ("Eiffel Tower") and many postal codes ("M5V 3L9").
 *
 * Follows the usage policy at https://operations.osmfoundation.org/policies/nominatim/ :
 * - identifying User-Agent (default Java/library agents get blocked)
 * - at most 1 request per second across the whole app
 * - results are cached, so repeated searches don't hit the service again
 * - can be switched off via config (nominatim.enabled=false) without a code change
 * - only called when a user submits a search (no autocomplete)
 * - attribution to OpenStreetMap is shown in the frontend
 */
@Component
public class NominatimClient {

    private static final Logger log = LoggerFactory.getLogger(NominatimClient.class);
    private static final long MIN_INTERVAL_MS = 1100; // a little over 1s, to be safe
    private static final int CACHE_SIZE = 500;

    private final RestClient http;
    private final boolean enabled;
    private long lastRequestAt = 0;

    /** Small LRU cache: query → result (Optional.empty() caches "not found" too). */
    private final Map<String, Optional<NominatimResult>> cache = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Optional<NominatimResult>> e) {
                    return size() > CACHE_SIZE;
                }
            });

    public NominatimClient(@Value("${nominatim.enabled:true}") boolean enabled,
                           @Value("${nominatim.user-agent}") String userAgent) {
        this.enabled = enabled;
        this.http = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader(HttpHeaders.USER_AGENT, userAgent)
                .build();
    }

    /**
     * Returns the best match, or empty if nothing was found, the fallback is disabled,
     * or Nominatim couldn't be reached (it's a fallback, so its failure isn't fatal).
     */
    public Optional<NominatimResult> search(String query) {
        if (!enabled) return Optional.empty();

        String key = query.trim().toLowerCase();
        Optional<NominatimResult> cached = cache.get(key);
        if (cached != null) return cached;

        try {
            throttle();
            List<NominatimResult> results = http.get()
                    .uri(u -> u.path("/search")
                            .queryParam("q", query)
                            .queryParam("format", "jsonv2")
                            .queryParam("limit", 1)
                            .queryParam("addressdetails", 1)
                            .queryParam("accept-language", "en")
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<NominatimResult>>() {});
            Optional<NominatimResult> result = (results == null || results.isEmpty())
                    ? Optional.empty() : Optional.of(results.get(0));
            cache.put(key, result);
            return result;
        } catch (RestClientException e) {
            log.warn("Nominatim lookup failed for '{}': {}", query, e.getMessage());
            return Optional.empty(); // not cached, so a later retry can succeed
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    /** Blocks so that requests from all users together stay under 1 per second. */
    private synchronized void throttle() throws InterruptedException {
        long wait = lastRequestAt + MIN_INTERVAL_MS - System.currentTimeMillis();
        if (wait > 0) Thread.sleep(wait);
        lastRequestAt = System.currentTimeMillis();
    }
}
