package ca.abdullahr2.weather_api.dto;

import java.util.List;

public record GeocodingResponse(List<Result> results) {
    public record Result(String name, double latitude, double longitude, String country, String admin1, String timezone) {

    }
}
