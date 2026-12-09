package ca.abdullahr2.weather_api.exception;

public class RecordNotFoundException extends RuntimeException {

    public RecordNotFoundException(Long id) {
        super("No saved weather request with id " + id);
    }
}
