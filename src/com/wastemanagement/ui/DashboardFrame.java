package com.wastemanagement.ui;

import com.wastemanagement.chart.BarChartBuilder;
import com.wastemanagement.chart.ChartValue;
import com.wastemanagement.chart.LineChartBuilder;
import com.wastemanagement.chart.PieChartBuilder;
import com.wastemanagement.model.DashboardSummary;
import com.wastemanagement.model.NamedTotal;
import com.wastemanagement.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

/** First screen after login. Cards and charts read completed collection totals. */
public class DashboardFrame extends JPanel implements Refreshable {

    private final ReportService reportService = new ReportService();
    private final BarChartBuilder barChart = new BarChartBuilder();
    private final PieChartBuilder pieChart = new PieChartBuilder();
    private final LineChartBuilder lineChart = new LineChartBuilder();
    private final StatCard areaCard = new StatCard("Collection areas");
    private final StatCard recordCard = new StatCard("Collection records");
    private final StatCard kilogramCard = new StatCard("Waste collected (kg)");
    private final StatCard pendingCard = new StatCard("Pending collections");
    private final StatCard completedCard = new StatCard("Completed collections");
    private final JPanel barHost = ChartView.host();
    private final JPanel pieHost = ChartView.host();
    private final JPanel lineHost = ChartView.host();

    public DashboardFrame() {
        super(new BorderLayout(0, 12));
        UiTheme.page(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel cards = new JPanel(new GridLayout(1, 5, 10, 0));
        cards.setOpaque(false);
        cards.add(areaCard);
        cards.add(recordCard);
        cards.add(kilogramCard);
        cards.add(pendingCard);
        cards.add(completedCard);

        JPanel topCharts = new JPanel(new GridLayout(1, 2, 10, 0));
        topCharts.setOpaque(false);
        topCharts.add(barHost);
        topCharts.add(pieHost);
        JPanel charts = new JPanel(new GridLayout(2, 1, 0, 10));
        charts.setOpaque(false);
        charts.add(topCharts);
        charts.add(lineHost);

        JLabel note = new JLabel("Kilograms and charts use Collected and Processed records only. Pending work is counted separately.");
        note.setFont(UiTheme.SMALL);
        note.setForeground(UiTheme.MUTED);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        JLabel heading = new JLabel("Dashboard");
        heading.setFont(UiTheme.HEADER);
        heading.setForeground(UiTheme.PRIMARY);
        north.add(heading, BorderLayout.NORTH);
        north.add(cards, BorderLayout.CENTER);
        north.add(note, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
    }

    public void display(DashboardSummary summary, List<NamedTotal> categories, List<NamedTotal> months) {
        areaCard.setValue(UiTheme.count(summary.getAreaCount()));
        recordCard.setValue(UiTheme.count(summary.getRecordCount()));
        kilogramCard.setValue(UiTheme.kilograms(summary.getCollectedKg()));
        pendingCard.setValue(UiTheme.count(summary.getPendingCount()));
        completedCard.setValue(UiTheme.count(summary.getCompletedCount()));
        ChartView.show(barHost, barChart.create("Waste collected by category", categories, ChartValue.KILOGRAMS));
        ChartView.show(pieHost, pieChart.createCompact("Waste category distribution", categories, ChartValue.KILOGRAMS));
        ChartView.show(lineHost, lineChart.create("Monthly waste collection", months, ChartValue.KILOGRAMS));
    }

    @Override
    public void refresh() throws SQLException {
        display(reportService.dashboard(), reportService.byCategory(null), reportService.byMonth(null));
    }

    private static final class StatCard extends JPanel {
        private final JLabel valueLabel = new JLabel("-");

        StatCard(String title) {
            super(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(UiTheme.cardBorder());
            valueLabel.setFont(UiTheme.NUMBER);
            valueLabel.setForeground(UiTheme.PRIMARY);
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(UiTheme.SMALL);
            titleLabel.setForeground(UiTheme.MUTED);
            add(valueLabel, BorderLayout.CENTER);
            add(titleLabel, BorderLayout.SOUTH);
        }

        void setValue(String value) {
            valueLabel.setText(value);
        }
    }
}
