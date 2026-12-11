package com.wastemanagement.chart;

import com.wastemanagement.model.NamedTotal;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.Font;
import java.text.DecimalFormat;
import java.util.List;

public class PieChartBuilder implements DatasetChart {

    @Override
    public JFreeChart create(String title, List<NamedTotal> data, ChartValue value) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<String>();
        List<NamedTotal> rows = ChartStyle.nonZero(data, value);
        for (NamedTotal row : rows) {
            dataset.setValue(row.getName(), Double.valueOf(ChartStyle.number(row, value)));
        }
        JFreeChart chart = ChartFactory.createPieChart(title, dataset, true, true, false);
        ChartStyle.apply(chart);
        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        plot.setLabelBackgroundPaint(java.awt.Color.WHITE);
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);
        plot.setSimpleLabels(false);
        String unit = value == ChartValue.KILOGRAMS ? "{0}: {1} kg ({2})" : "{0}: {1} ({2})";
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                unit, new DecimalFormat("#,##0"), new DecimalFormat("0.0%")));
        for (int i = 0; i < rows.size(); i++) {
            plot.setSectionPaint(rows.get(i).getName(), ChartStyle.color(rows.get(i).getName(), i));
        }
        return chart;
    }

    /** Legend only. Used where eight leader lines would overlap. */
    public JFreeChart createCompact(String title, List<NamedTotal> data, ChartValue value) {
        JFreeChart chart = create(title, data, value);
        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setLabelGenerator(null);
        plot.setLegendLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}  {2}", new DecimalFormat("#,##0"), new DecimalFormat("0.0%")));
        return chart;
    }
}
