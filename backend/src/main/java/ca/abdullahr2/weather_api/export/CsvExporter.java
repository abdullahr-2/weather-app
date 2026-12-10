package ca.abdullahr2.weather_api.export;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;

/**
 * One row per day (a "long" table), which is what spreadsheets and data tools handle best.
 * The request's details are repeated on each of its rows so every row stands on its own.
 */
@Component
public class CsvExporter implements Exporter {

    private static final String[] HEADER = {
            "request_id", "location_query", "location_name", "region", "country", "latitude", "longitude",
            "start_date", "end_date", "notes", "date", "temp_max_c", "temp_min_c", "conditions", "precipitation_mm"};

    @Override
    public ExportFormat format() {
        return ExportFormat.CSV;
    }

    @Override
    public byte[] export(List<WeatherRequestResponse> requests) {
        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // byte-order mark: makes Excel read the file as UTF-8 (accents like "Île")
        sb.append(String.join(",", HEADER)).append("\r\n"); // RFC 4180 uses CRLF line endings

        for (WeatherRequestResponse r : requests) {
            for (WeatherRequestResponse.Day d : r.temperatures()) {
                sb.append(row(
                        text(String.valueOf(r.id())), text(r.locationQuery()), text(r.location().name()),
                        text(r.location().region()), text(r.location().country()),
                        num(r.location().latitude()), num(r.location().longitude()),
                        text(r.startDate().toString()), text(r.endDate().toString()), text(r.notes()),
                        text(d.date().toString()), num(d.tempMax()), num(d.tempMin()),
                        text(d.description()), num(d.precipitation())));
            }
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String row(String... cells) {
        return Stream.of(cells).collect(Collectors.joining(",")) + "\r\n";
    }

    private static String num(Number n) {
        return n == null ? "" : n.toString();
    }

    /**
     * Escapes a text cell. Two concerns:
     * 1. Commas, quotes or newlines → wrap in quotes and double any quotes (RFC 4180).
     * 2. "CSV injection": a cell starting with = + - @ can run as a formula when opened in
     *    Excel. Text cells (user input like notes) get a leading ' so they stay plain text.
     */
    static String text(String value) {
        if (value == null) return "";
        String v = value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
