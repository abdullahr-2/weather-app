package ca.abdullahr2.weather_api.client;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

import ca.abdullahr2.weather_api.dto.VideoResult;
import ca.abdullahr2.weather_api.exception.FeatureUnavailableException;

/**
 * YouTube Data API v3 search. The key stays on the server: the browser never sees it.
 *
 * Each search costs 100 units of a 10,000/day free quota (~100 searches a day), so results
 * are cached for a few hours; repeated searches for the same place cost nothing.
 */
@Component
public class YouTubeClient {

    private static final Logger log = LoggerFactory.getLogger(YouTubeClient.class);
    private static final Duration CACHE_TTL = Duration.ofHours(6);
    private static final int CACHE_SIZE = 200;

    private final RestClient http = RestClient.create("https://www.googleapis.com/youtube/v3");
    private final String apiKey;

    private record CacheEntry(List<VideoResult> videos, Instant fetchedAt) {}

    private final Map<String, CacheEntry> cache = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> e) {
                    return size() > CACHE_SIZE;
                }
            });

    public YouTubeClient(@Value("${youtube.api.key:}") String apiKey) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        if (this.apiKey.isEmpty()) {
            log.info("YOUTUBE_API_KEY is not set: location videos are disabled.");
        }
    }

    public List<VideoResult> search(String query, int max) {
        if (apiKey.isEmpty()) {
            throw new FeatureUnavailableException("Video search isn't configured on this server (no YouTube API key).");
        }

        String key = query.toLowerCase() + "|" + max;
        CacheEntry cached = cache.get(key);
        if (cached != null && cached.fetchedAt().plus(CACHE_TTL).isAfter(Instant.now())) {
            return cached.videos();
        }

        try {
            SearchResponse response = http.get()
                    .uri(u -> u.path("/search")
                            .queryParam("part", "snippet")
                            .queryParam("type", "video")
                            .queryParam("q", query)
                            .queryParam("maxResults", max)
                            .queryParam("videoEmbeddable", "true") // only videos we can play in the page
                            .queryParam("safeSearch", "strict")
                            .queryParam("relevanceLanguage", "en")
                            .queryParam("key", apiKey)
                            .build())
                    .retrieve()
                    .body(SearchResponse.class);

            List<VideoResult> videos = response == null || response.items() == null ? List.of()
                    : response.items().stream().map(YouTubeClient::toVideo).filter(Objects::nonNull).toList();
            cache.put(key, new CacheEntry(videos, Instant.now()));
            return videos;
        } catch (RestClientException e) {
            // Usually quota exceeded (403) or an invalid key. Never log the URL: it contains the key.
            log.warn("YouTube search failed: {}", e.getClass().getSimpleName());
            throw new FeatureUnavailableException("Videos are temporarily unavailable. Please try again later.");
        }
    }

    private static VideoResult toVideo(SearchResponse.Item item) {
        if (item.id() == null || item.id().videoId() == null || item.snippet() == null) return null;
        var s = item.snippet();
        String thumb = s.thumbnails() == null ? null
                : s.thumbnails().medium() != null ? s.thumbnails().medium().url()
                : s.thumbnails().defaultThumb() != null ? s.thumbnails().defaultThumb().url() : null;
        // YouTube returns HTML-escaped titles ("Tokyo&#39;s best"), so unescape them.
        return new VideoResult(item.id().videoId(), HtmlUtils.htmlUnescape(s.title()),
                HtmlUtils.htmlUnescape(s.channelTitle()), thumb, s.publishedAt());
    }

    /** Only the parts of YouTube's response we use. */
    record SearchResponse(List<Item> items) {
        record Item(Id id, Snippet snippet) {}
        record Id(String videoId) {}
        record Snippet(String title, String channelTitle, String publishedAt, Thumbnails thumbnails) {}
        record Thumbnails(Thumbnail medium,
                          @com.fasterxml.jackson.annotation.JsonProperty("default") Thumbnail defaultThumb) {}
        record Thumbnail(String url) {}
    }
}
