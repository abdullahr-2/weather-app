package ca.abdullahr2.weather_api.export;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;

/** A printable report built with OpenPDF: one section per request with a daily table. */
@Component
public class PdfExporter implements Exporter {

    private static final Color ACCENT = new Color(2, 132, 199);   // sky-600, matches the app
    private static final Color MUTED = new Color(100, 116, 139);  // slate-500
    private static final Color HEADER_BG = new Color(241, 245, 249);

    private static final Font TITLE = new Font(Font.HELVETICA, 20, Font.BOLD);
    private static final Font H2 = new Font(Font.HELVETICA, 14, Font.BOLD, ACCENT);
    private static final Font BODY = new Font(Font.HELVETICA, 10);
    private static final Font BOLD = new Font(Font.HELVETICA, 10, Font.BOLD);
    private static final Font SMALL = new Font(Font.HELVETICA, 9, Font.NORMAL, MUTED);

    @Override
    public ExportFormat format() {
        return ExportFormat.PDF;
    }

    @Override
    public byte[] export(List<WeatherRequestResponse> requests) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(doc, out);
        doc.addTitle("Saved weather requests");
        doc.addCreator("Weather App by Abdullah");
        doc.open();

        doc.add(new Paragraph("Saved weather requests", TITLE));
        doc.add(new Paragraph("Exported " + LocalDate.now() + " · " + requests.size()
                + (requests.size() == 1 ? " request" : " requests"), SMALL));

        for (WeatherRequestResponse r : requests) {
            addRequest(doc, r);
        }
        if (requests.isEmpty()) {
            doc.add(new Paragraph("\nNo saved requests.", BODY));
        }

        doc.close();
        return out.toByteArray();
    }

    private void addRequest(Document doc, WeatherRequestResponse r) {
        var loc = r.location();
        String place = Stream.of(loc.region(), loc.country())
                .filter(s -> s != null && !s.isBlank()).collect(Collectors.joining(", "));

        Paragraph heading = new Paragraph(loc.name() + (place.isEmpty() ? "" : "  (" + place + ")"), H2);
        heading.setSpacingBefore(18);
        heading.setSpacingAfter(4);
        doc.add(heading);

        var s = r.summary();
        doc.add(line("Dates: ", r.startDate() + " to " + r.endDate()
                + "   ·   Request #" + r.id() + ", searched as \"" + r.locationQuery() + "\""));
        if (r.notes() != null) doc.add(line("Notes: ", r.notes()));
        doc.add(line("Average high / low: ", temp(s.avgHigh()) + " / " + temp(s.avgLow())
                + "   ·   Warmest: " + temp(s.highest()) + "   ·   Coldest: " + temp(s.lowest())
                + "   ·   Precipitation: " + (s.totalPrecipitation() == null ? "n/a" : s.totalPrecipitation() + " mm")));

        PdfPTable table = new PdfPTable(new float[] {2.2f, 3f, 1.2f, 1.2f, 1.6f});
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        table.setHeaderRows(1); // repeat the header if the table continues on the next page
        for (String h : new String[] {"Date", "Conditions", "High", "Low", "Precipitation"}) {
            PdfPCell cell = cell(h, BOLD, h.equals("Date") || h.equals("Conditions") ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
            cell.setBackgroundColor(HEADER_BG);
            table.addCell(cell);
        }
        for (var d : r.temperatures()) {
            table.addCell(cell(d.date().toString(), BODY, Element.ALIGN_LEFT));
            table.addCell(cell(d.description() == null ? "n/a" : d.description(), BODY, Element.ALIGN_LEFT));
            table.addCell(cell(temp(d.tempMax()), BODY, Element.ALIGN_RIGHT));
            table.addCell(cell(temp(d.tempMin()), BODY, Element.ALIGN_RIGHT));
            table.addCell(cell(d.precipitation() == null ? "n/a" : d.precipitation() + " mm", BODY, Element.ALIGN_RIGHT));
        }
        doc.add(table);
    }

    private static Paragraph line(String label, String value) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label, BOLD));
        p.add(new Chunk(value, BODY));
        return p;
    }

    private static PdfPCell cell(String text, Font font, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setHorizontalAlignment(align);
        c.setPadding(5);
        c.setBorderColor(new Color(226, 232, 240));
        return c;
    }

    private static String temp(Double t) {
        return t == null ? "n/a" : t + " °C";
    }
}
