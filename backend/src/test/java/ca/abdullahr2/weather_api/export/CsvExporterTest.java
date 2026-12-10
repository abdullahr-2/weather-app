package ca.abdullahr2.weather_api.export;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CsvExporterTest {

    @Test
    void leavesPlainTextAlone() {
        assertEquals("Toronto", CsvExporter.text("Toronto"));
    }

    @Test
    void quotesCellsWithCommas() {
        assertEquals("\"Paris, France\"", CsvExporter.text("Paris, France"));
    }

    @Test
    void doublesQuotesInsideCells() {
        assertEquals("\"The \"\"big\"\" trip\"", CsvExporter.text("The \"big\" trip"));
    }

    @Test
    void neutralisesFormulaInjection() {
        // A leading ' stops Excel treating it as a formula; the quotes are then CSV-escaped.
        assertEquals("\"'=HYPERLINK(\"\"http://evil\"\")\"", CsvExporter.text("=HYPERLINK(\"http://evil\")"));
        assertEquals("'+1", CsvExporter.text("+1"));
        assertEquals("'@SUM(A1)", CsvExporter.text("@SUM(A1)"));
    }

    @Test
    void emptyForNull() {
        assertEquals("", CsvExporter.text(null));
    }
}
