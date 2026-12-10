package ca.abdullahr2.weather_api.export;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;

/** A readable report: one section per request with a summary and a daily table. */
@Component
public class MarkdownExporter implements Exporter {

    @Override
    public ExportFormat format() {
        return ExportFormat.MARKDOWN;
    }

    @Override
    public byte[] export(List<WeatherRequestResponse> requests) {
        StringBuilder md = new StringBuilder();
        md.append("# Saved weather requests\n\n");
        md.append("Exported ").append(LocalDate.now()).append(" · ").append(requests.size())
          .append(requests.size() == 1 ? " request" : " requests").append("\n");

        for (WeatherRequestResponse r : requests) {
            var loc = r.location();
            String place = Stream.of(loc.region(), loc.country())
                    .filter(s -> s != null && !s.isBlank()).collect(Collectors.joining(", "));
            var s = r.summary();

            md.append("\n## ").append(esc(loc.name()));
            if (!place.isEmpty()) md.append(" (").append(esc(place)).append(')');
            md.append("\n\n");
            md.append("- **Request:** #").append(r.id()).append(", searched as \"").append(esc(r.locationQuery())).append("\"\n");
            md.append("- **Dates:** ").append(r.startDate()).append(" to ").append(r.endDate()).append('\n');
            md.append("- **Coordinates:** ").append(loc.latitude()).append(", ").append(loc.longitude()).append('\n');
            if (r.notes() != null) md.append("- **Notes:** ").append(esc(r.notes())).append('\n');
            md.append("- **Average high / low:** ").append(temp(s.avgHigh())).append(" / ").append(temp(s.avgLow())).append('\n');
            md.append("- **Warmest / coldest:** ").append(temp(s.highest())).append(" / ").append(temp(s.lowest())).append('\n');
            md.append("- **Total precipitation:** ")
              .append(s.totalPrecipitation() == null ? "n/a" : s.totalPrecipitation() + " mm").append("\n\n");

            md.append("| Date | Conditions | High | Low | Precipitation |\n");
            md.append("|---|---|---:|---:|---:|\n");
            for (var d : r.temperatures()) {
                md.append("| ").append(d.date())
                  .append(" | ").append(d.description() == null ? "n/a" : esc(d.description()))
                  .append(" | ").append(temp(d.tempMax()))
                  .append(" | ").append(temp(d.tempMin()))
                  .append(" | ").append(d.precipitation() == null ? "n/a" : d.precipitation() + " mm")
                  .append(" |\n");
            }
        }
        return md.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String temp(Double t) {
        return t == null ? "n/a" : t + " °C";
    }

    /** Escape characters that would break a table cell or start Markdown formatting. */
    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("*", "\\*").replace("_", "\\_")
                .replace("\r", " ").replace("\n", " ");
    }
}
