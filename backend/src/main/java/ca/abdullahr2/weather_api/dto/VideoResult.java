package ca.abdullahr2.weather_api.dto;

/** A YouTube video about a location, in the shape our frontend needs. */
public record VideoResult(String videoId, String title, String channel, String thumbnailUrl, String publishedAt) {}
