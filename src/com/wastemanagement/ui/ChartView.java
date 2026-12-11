package com.wastemanagement.ui;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

public final class ChartView {

    private ChartView() {
    }

    public static JPanel host() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        return panel;
    }

    public static ChartPanel show(JPanel host, JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(460, 250));
        panel.setMaximumDrawWidth(2400);
        panel.setMaximumDrawHeight(1600);
        panel.setBackground(Color.WHITE);
        host.removeAll();
        host.add(panel, BorderLayout.CENTER);
        host.revalidate();
        host.repaint();
        return panel;
    }
}
