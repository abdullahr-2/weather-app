package ca.abdullahr2.weather_api.export;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ca.abdullahr2.weather_api.exception.InvalidInputException;
import ca.abdullahr2.weather_api.service.WeatherRequestService;

/** Looks up the right Exporter for a format and names the downloaded file. */
@Service
public class ExportService {

    private final WeatherRequestService requests;
    private final Map<ExportFormat, Exporter> exporters = new EnumMap<>(ExportFormat.class);

    /** Spring passes in every Exporter bean it found. */
    public ExportService(WeatherRequestService requests, List<Exporter> exporterBeans) {
        this.requests = requests;
        exporterBeans.forEach(e -> exporters.put(e.format(), e));
    }

    public record ExportFile(String filename, String contentType, byte[] content) {}

    public ExportFile exportAll(String formatParam) {
        ExportFormat format = parse(formatParam);
        byte[] bytes = exporters.get(format).export(requests.findAll());
        return new ExportFile("weather-requests-" + LocalDate.now() + "." + format.extension(),
                format.contentType(), bytes);
    }

    public ExportFile exportOne(Long id, String formatParam) {
        ExportFormat format = parse(formatParam);
        byte[] bytes = exporters.get(format).export(List.of(requests.findById(id))); // 404 if missing
        return new ExportFile("weather-request-" + id + "." + format.extension(), format.contentType(), bytes);
    }

    private ExportFormat parse(String value) {
        return ExportFormat.parse(value).orElseThrow(() -> new InvalidInputException(Map.of("format",
                "Unsupported format '" + value + "'. Use one of: " + Arrays.stream(ExportFormat.values())
                        .map(ExportFormat::extension).collect(Collectors.joining(", ")))));
    }
}
