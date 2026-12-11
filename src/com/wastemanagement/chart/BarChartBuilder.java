package com.wastemanagement.chart;

import com.wastemanagement.model.NamedTotal;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Font;
import java.awt.Paint;
import java.text.DecimalFormat;
import java.util.List;

/** A bar renderer that gives each category its own colour. */
class ColourBarRenderer extends BarRenderer {

    private final List<NamedTotal> rows;

    ColourBarRenderer(List<NamedTotal> rows) {
        this.rows = rows;
    }

    @Override
    public Paint getItemPaint(int row, int column) {
        if (column >= 0 && column < rows.size()) {
            return ChartStyle.color(rows.get(column).getName(), column);
        }
        return super.getItemPaint(row, column);
    }
}

public class BarChartBuilder implements DatasetChart {

    @Override
    public JFreeChart create(String title, List<NamedTotal> data, ChartValue value) {
        List<NamedTotal> rows = ChartStyle.nonZero(data, value);
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String series = value == ChartValue.KILOGRAMS ? "Kilograms" : "Records";
        for (NamedTotal row : rows) {
            dataset.addValue(ChartStyle.number(row, value), series, row.getName());
        }
        String range = value == ChartValue.KILOGRAMS ? "Quantity (kg)" : "Records";
        JFreeChart chart = ChartFactory.createBarChart(
                title, "", range, dataset, PlotOrientation.VERTICAL, false, true, false);
        ChartStyle.apply(chart);
        ColourBarRenderer renderer = new ColourBarRenderer(rows);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator(
                "{2}", new DecimalFormat("#,##0")));
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        chart.getCategoryPlot().setRenderer(renderer);
        chart.getCategoryPlot().getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        return chart;
    }
}
