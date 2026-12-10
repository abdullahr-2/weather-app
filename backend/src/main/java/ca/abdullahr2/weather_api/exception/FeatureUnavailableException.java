package ca.abdullahr2.weather_api.exception;

/** An optional integration (e.g. YouTube) isn't configured or is temporarily unavailable → 503. */
public class FeatureUnavailableException extends RuntimeException {

    public FeatureUnavailableException(String message) {
        super(message);
    }
}
