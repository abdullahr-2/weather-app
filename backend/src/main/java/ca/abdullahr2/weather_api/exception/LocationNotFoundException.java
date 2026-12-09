package ca.abdullahr2.weather_api.exception;

public class LocationNotFoundException extends RuntimeException {

    public LocationNotFoundException(String query) {
        super("Could not find a location matching \"" + query + "\"");
    }
}
