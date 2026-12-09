package ca.abdullahr2.weather_api.service;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import ca.abdullahr2.weather_api.client.NominatimClient;
import ca.abdullahr2.weather_api.client.OpenMeteoClient;
import ca.abdullahr2.weather_api.dto.GeocodingResponse;
import ca.abdullahr2.weather_api.dto.NominatimResult;
import ca.abdullahr2.weather_api.dto.WeatherResponse;
import ca.abdullahr2.weather_api.exception.LocationNotFoundException;
import lombok.RequiredArgsConstructor;

/**
 * Turns whatever the user typed (city, postal code, landmark, "lat,lon") into a real place
 * with coordinates. Shared by the live weather search and the saved weather requests, so
 * both validate locations the same way.
 */
@Service
@RequiredArgsConstructor
public class LocationResolver {

    /** Matches "lat,lon", e.g. "43.65,-79.38" or "43.65, -79.38". */
    private static final Pattern COORDINATES =
            Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*$");

    private final OpenMeteoClient openMeteo;
    private final NominatimClient nominatim;

    /** Returns the best match, or throws LocationNotFoundException. */
    public WeatherResponse.Location resolve(String rawQuery) {
        String query = rawQuery.trim();

        // 1. GPS coordinates: no geocoding needed (also used by "Use my location").
        Matcher m = COORDINATES.matcher(query);
        if (m.matches()) {
            double lat = Double.parseDouble(m.group(1));
            double lon = Double.parseDouble(m.group(2));
            if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
                throw new LocationNotFoundException(query);
            }
            // Try to name the place ("Toronto"), but keep the user's exact coordinates for the
            // weather. If reverse geocoding finds nothing (e.g. at sea), show the numbers.
            return nominatim.reverse(lat, lon)
                    .map(this::fromNominatim)
                    .map(l -> new WeatherResponse.Location(l.name(), l.region(), l.country(), lat, lon))
                    .orElse(new WeatherResponse.Location(
                            String.format(Locale.ROOT, "%.4f, %.4f", lat, lon), null, null, lat, lon));
        }

        // 2. Open-Meteo's geocoder: fast and unlimited, good for city names and US zips.
        Optional<WeatherResponse.Location> found = openMeteo.geocode(query).map(this::fromOpenMeteo);

        // 3. Nominatim (OpenStreetMap): landmarks, Canadian/UK postal codes, "City, Country".
        if (found.isEmpty()) {
            found = nominatim.search(query).map(this::fromNominatim);
        }

        // 4. Last resort: Open-Meteo with just the part before the first comma.
        if (found.isEmpty() && query.contains(",")) {
            found = openMeteo.geocode(query.substring(0, query.indexOf(',')).trim()).map(this::fromOpenMeteo);
        }

        return found.orElseThrow(() -> new LocationNotFoundException(query));
    }

    private WeatherResponse.Location fromOpenMeteo(GeocodingResponse.Result r) {
        return new WeatherResponse.Location(r.name(), r.admin1(), r.country(), r.latitude(), r.longitude());
    }

    private WeatherResponse.Location fromNominatim(NominatimResult r) {
        NominatimResult.Address a = r.address();
        String locality = a == null ? null
                : firstNonBlank(a.city(), a.town(), a.village(), a.hamlet(), a.municipality(), a.county());

        // Landmarks have a name ("Eiffel Tower"); postal codes usually don't, so fall back
        // to the postcode, then the locality, then the first part of the full address.
        String name = firstNonBlank(r.name(),
                a == null ? null : a.postcode(),
                locality,
                r.displayName() == null ? null : r.displayName().split(",")[0]);

        // Region = "Toronto, Ontario" (locality is skipped if it's already the name).
        String state = a == null ? null : a.state();
        String region = Stream.of(locality, state)
                .filter(s -> s != null && !s.isBlank() && !s.equals(name))
                .distinct()
                .collect(Collectors.joining(", "));

        return new WeatherResponse.Location(name, region.isEmpty() ? null : region,
                a == null ? null : a.country(), r.latitude(), r.longitude());
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }
}
