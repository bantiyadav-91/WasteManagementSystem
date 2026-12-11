package com.wastemanagement.chart;

import com.wastemanagement.model.NamedTotal;
import org.jfree.chart.JFreeChart;

import java.util.List;

/**
 * One chart style. Dashboard and reports call the same implementations,
 * so a pie chart is drawn in one place only.
 */
public interface DatasetChart {

    JFreeChart create(String title, List<NamedTotal> data, ChartValue value);
}
