package com.wastemanagement.chart;

import com.wastemanagement.model.NamedTotal;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.title.LegendTitle;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ChartStyle {

    static final Color[] PALETTE = {
            new Color(0x2E7D32),
            new Color(0x1565C0),
            new Color(0xEF6C00),
            new Color(0x00897B),
            new Color(0x6A1B9A),
            new Color(0xC62828),
            new Color(0xF9A825),
            new Color(0x546E7A)
    };

    private static final Map<String, Color> NAMED = new HashMap<String, Color>();

    static {
        NAMED.put("Organic Waste", new Color(0x2E7D32));
        NAMED.put("Plastic Waste", new Color(0x1565C0));
        NAMED.put("Paper Waste", new Color(0xF9A825));
        NAMED.put("Glass Waste", new Color(0x00897B));
        NAMED.put("Metal Waste", new Color(0x6D4C41));
        NAMED.put("Electronic Waste", new Color(0x6A1B9A));
        NAMED.put("Hazardous Waste", new Color(0xC62828));
        NAMED.put("General Waste", new Color(0x546E7A));
        NAMED.put("Pending", new Color(0xEF6C00));
        NAMED.put("Collected", new Color(0x1565C0));
        NAMED.put("Processed", new Color(0x2E7D32));
        NAMED.put("Ward 1", new Color(0x1B5E20));
        NAMED.put("Ward 2", new Color(0x2E7D32));
        NAMED.put("Ward 3", new Color(0x66BB6A));
        NAMED.put("Residential Area A", new Color(0x1565C0));
        NAMED.put("Market Area", new Color(0xEF6C00));
        NAMED.put("Commercial Area", new Color(0x00897B));
    }

    private ChartStyle() {
    }

    static Color color(String name, int index) {
        Color named = NAMED.get(name);
        if (named != null) {
            return named;
        }
        return PALETTE[Math.abs(index) % PALETTE.length];
    }

    static double number(NamedTotal row, ChartValue value) {
        if (value == ChartValue.RECORDS) {
            return row.getRecords();
        }
        return row.getKilograms().doubleValue();
    }

    static boolean positive(NamedTotal row, ChartValue value) {
        return number(row, value) > 0;
    }

    static void apply(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 16));
        chart.getTitle().setPaint(new Color(0x1B5E20));
        LegendTitle legend = chart.getLegend();
        if (legend != null) {
            legend.setItemFont(new Font("SansSerif", Font.PLAIN, 12));
            legend.setBackgroundPaint(Color.WHITE);
        }
        Plot plot = chart.getPlot();
        plot.setBackgroundPaint(new Color(0xF7F8F7));
        plot.setOutlineVisible(false);
        if (plot instanceof CategoryPlot) {
            CategoryPlot categoryPlot = (CategoryPlot) plot;
            categoryPlot.setRangeGridlinePaint(new Color(0xD5DDD5));
            categoryPlot.setRangeGridlineStroke(new BasicStroke(1f));
            categoryPlot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
            categoryPlot.getRangeAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
            categoryPlot.getDomainAxis().setLabelFont(new Font("SansSerif", Font.BOLD, 12));
            categoryPlot.getRangeAxis().setLabelFont(new Font("SansSerif", Font.BOLD, 12));
            categoryPlot.getRangeAxis().setUpperMargin(0.18);
        }
    }

    static List<NamedTotal> nonZero(List<NamedTotal> data, ChartValue value) {
        java.util.ArrayList<NamedTotal> rows = new java.util.ArrayList<NamedTotal>();
        for (NamedTotal row : data) {
            if (positive(row, value)) {
                rows.add(row);
            }
        }
        return rows;
    }
}
