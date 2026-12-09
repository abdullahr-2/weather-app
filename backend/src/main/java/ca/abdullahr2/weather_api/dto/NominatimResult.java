package ca.abdullahr2.weather_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One result from Nominatim's /search?format=jsonv2&addressdetails=1.
 * Note: Nominatim sends lat/lon as STRINGS ("43.64"), hence the helper methods.
 */
public record NominatimResult(String lat, String lon, String name,
                              @JsonProperty("display_name") String displayName,
                              Address address) {

    /** Address keys follow OSM tagging and vary by place, so every field may be null. */
    public record Address(String city, String town, String village, String hamlet,
                          String municipality, String county, String state,
                          String country, String postcode) {}

    public double latitude()  { return Double.parseDouble(lat); }
    public double longitude() { return Double.parseDouble(lon); }
}
