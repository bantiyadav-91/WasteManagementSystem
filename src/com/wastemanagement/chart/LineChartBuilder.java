package com.wastemanagement.chart;

import com.wastemanagement.model.NamedTotal;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.text.DecimalFormat;
import java.util.List;

public class LineChartBuilder implements DatasetChart {

    @Override
    public JFreeChart create(String title, List<NamedTotal> data, ChartValue value) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String series = "Kilograms";
        for (NamedTotal row : data) {
            dataset.addValue(ChartStyle.number(row, value), series, row.getName());
        }
        JFreeChart chart = ChartFactory.createLineChart(
                title, "Month", "Quantity (kg)", dataset, PlotOrientation.VERTICAL, true, true, false);
        ChartStyle.apply(chart);
        LineAndShapeRenderer renderer = new LineAndShapeRenderer(true, true);
        renderer.setSeriesPaint(0, new Color(0x1565C0));
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesShapesVisible(0, true);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator(
                "{2}", new DecimalFormat("#,##0")));
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        chart.getCategoryPlot().setRenderer(renderer);
        return chart;
    }
}
