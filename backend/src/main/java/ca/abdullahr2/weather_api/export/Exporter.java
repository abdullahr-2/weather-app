package ca.abdullahr2.weather_api.export;

import java.util.List;

import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;

/**
 * One implementation per format. Spring finds every @Component that implements this,
 * so adding a format (e.g. XML) means adding one class: nothing else changes.
 */
public interface Exporter {

    ExportFormat format();

    byte[] export(List<WeatherRequestResponse> requests);
}
