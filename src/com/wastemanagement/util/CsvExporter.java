package com.wastemanagement.util;

import com.wastemanagement.model.WasteCollection;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/** Writes a collection report with ordinary Java file classes. No extra library is used. */
public final class CsvExporter {

    private CsvExporter() {
    }

    // REPORT:START csv-export
    public static void writeCollections(List<WasteCollection> rows, Path file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file.toFile()), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writer.write("Collection ID,Collection Date,Area,Category,Quantity (kg),Collector Name,Collection Status,Remarks");
            writer.newLine();
            for (WasteCollection row : rows) {
                writer.write(join(
                        cell(Integer.toString(row.getCollectionId())),
                        cell(row.getCollectionDate().toString()),
                        cell(row.getAreaName()),
                        cell(row.getCategoryName()),
                        cell(row.getQuantityKg().setScale(2, RoundingMode.HALF_UP).toPlainString()),
                        cell(row.getCollectorName()),
                        cell(row.getCollectionStatus()),
                        cell(row.getRemarks() == null ? "" : row.getRemarks())));
                writer.newLine();
            }
        }
    }
    // REPORT:END csv-export

    static String cell(String value) {
        String text = value == null ? "" : value;
        boolean mustQuote = text.indexOf(',') >= 0
                || text.indexOf('"') >= 0
                || text.indexOf('\n') >= 0
                || text.indexOf('\r') >= 0;
        String escaped = text.replace("\"", "\"\"");
        if (mustQuote) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private static String join(String... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                line.append(',');
            }
            line.append(values[i]);
        }
        return line.toString();
    }
}
