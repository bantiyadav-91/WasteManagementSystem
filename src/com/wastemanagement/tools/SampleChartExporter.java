package com.wastemanagement.tools;

import com.wastemanagement.chart.BarChartBuilder;
import com.wastemanagement.chart.ChartValue;
import com.wastemanagement.chart.LineChartBuilder;
import com.wastemanagement.chart.PieChartBuilder;
import com.wastemanagement.model.NamedTotal;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Draws the report charts with the same JFreeChart classes the screens use.
 * The numbers come from database/chart_totals.csv, which is the completed-collection
 * total of database/waste_management_db.sql.
 */
public final class SampleChartExporter {

    private SampleChartExporter() {
    }

    public static void export(Path output) throws IOException {
        Files.createDirectories(output);
        Path source = Path.of("database", "chart_totals.csv");
        List<NamedTotal> categories = read(source, "category");
        List<NamedTotal> areas = read(source, "area");
        List<NamedTotal> months = read(source, "month");
        List<NamedTotal> statuses = read(source, "status");
        categories.sort(byKilograms());
        areas.sort(byKilograms());
        PieChartBuilder pie = new PieChartBuilder();
        BarChartBuilder bar = new BarChartBuilder();
        LineChartBuilder line = new LineChartBuilder();
        save(output.resolve("waste_category_distribution_pie.png"),
                pie.create("Waste Category Distribution", categories, ChartValue.KILOGRAMS));
        save(output.resolve("waste_quantity_by_category_bar.png"),
                bar.create("Waste Quantity by Category", categories, ChartValue.KILOGRAMS));
        save(output.resolve("waste_collection_by_area_bar.png"),
                bar.create("Waste Collection by Area", areas, ChartValue.KILOGRAMS));
        save(output.resolve("monthly_waste_collection_trend.png"),
                line.create("Monthly Waste Collection Trend", months, ChartValue.KILOGRAMS));
        save(output.resolve("collection_status_distribution_pie.png"),
                pie.create("Collection Status Distribution", statuses, ChartValue.RECORDS));
        System.out.println("Charts written to " + output.toAbsolutePath());
    }

    private static void save(Path file, JFreeChart chart) throws IOException {
        ChartUtils.saveChartAsPNG(file.toFile(), chart, 1100, 640);
    }

    private static Comparator<NamedTotal> byKilograms() {
        return new Comparator<NamedTotal>() {
            @Override
            public int compare(NamedTotal left, NamedTotal right) {
                return right.getKilograms().compareTo(left.getKilograms());
            }
        };
    }

    private static List<NamedTotal> read(Path source, String series) throws IOException {
        List<NamedTotal> rows = new ArrayList<NamedTotal>();
        List<String> lines = Files.readAllLines(source, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 4 || !series.equals(parts[0])) {
                continue;
            }
            rows.add(new NamedTotal(parts[1], new BigDecimal(parts[2]), Integer.parseInt(parts[3])));
        }
        return rows;
    }
}
