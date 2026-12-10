package ca.abdullahr2.weather_api.export;

import java.util.Arrays;
import java.util.Optional;

/** The formats saved requests can be exported to. */
public enum ExportFormat {
    JSON("json", "application/json"),
    CSV("csv", "text/csv; charset=UTF-8"),
    MARKDOWN("md", "text/markdown; charset=UTF-8"),
    PDF("pdf", "application/pdf");

    private final String extension;
    private final String contentType;

    ExportFormat(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    public String extension() { return extension; }
    public String contentType() { return contentType; }

    /** Accepts "json", "csv", "md"/"markdown", "pdf" (any case). */
    public static Optional<ExportFormat> parse(String value) {
        if (value == null) return Optional.empty();
        String v = value.trim().toLowerCase();
        if (v.equals("markdown")) return Optional.of(MARKDOWN);
        return Arrays.stream(values()).filter(f -> f.extension.equals(v)).findFirst();
    }
}
