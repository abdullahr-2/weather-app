package ca.abdullahr2.weather_api.export;

import java.util.List;

import org.springframework.stereotype.Component;

import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

/** Same JSON as the API returns, pretty-printed so it's readable in a text editor. */
@Component
@RequiredArgsConstructor
public class JsonExporter implements Exporter {

    private final JsonMapper jsonMapper; // Spring Boot's configured mapper, so output matches the API

    @Override
    public ExportFormat format() {
        return ExportFormat.JSON;
    }

    @Override
    public byte[] export(List<WeatherRequestResponse> requests) {
        return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(requests);
    }
}
