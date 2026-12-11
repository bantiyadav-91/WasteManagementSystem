package com.wastemanagement.ui;

import com.wastemanagement.chart.BarChartBuilder;
import com.wastemanagement.chart.ChartValue;
import com.wastemanagement.chart.LineChartBuilder;
import com.wastemanagement.chart.PieChartBuilder;
import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.CollectionArea;
import com.wastemanagement.model.CollectionFilter;
import com.wastemanagement.model.NamedTotal;
import com.wastemanagement.model.WasteCategory;
import com.wastemanagement.model.WasteCollection;
import com.wastemanagement.service.AreaService;
import com.wastemanagement.service.CategoryService;
import com.wastemanagement.service.ReportService;
import com.wastemanagement.ui.table.CollectionTableModel;
import com.wastemanagement.ui.table.SummaryTableModel;
import com.wastemanagement.util.ComboItem;
import com.wastemanagement.util.CsvExporter;
import com.wastemanagement.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

/** Filtered tables, three JFreeChart views and a CSV export. */
public class ReportsFrame extends JPanel implements Refreshable {

    private final ReportService reportService = new ReportService();
    private final CategoryService categoryService = new CategoryService();
    private final AreaService areaService = new AreaService();
    private final PieChartBuilder pieChart = new PieChartBuilder();
    private final BarChartBuilder barChart = new BarChartBuilder();
    private final LineChartBuilder lineChart = new LineChartBuilder();
    private final CollectionTableModel recordsModel = new CollectionTableModel();
    private final SummaryTableModel categoryModel = new SummaryTableModel("Category");
    private final SummaryTableModel areaModel = new SummaryTableModel("Area");
    private final SummaryTableModel monthModel = new SummaryTableModel("Month");
    private final JTextField fromField = new JTextField(10);
    private final JTextField toField = new JTextField(10);
    private final JComboBox<ComboItem> categoryFilter = new JComboBox<ComboItem>();
    private final JComboBox<ComboItem> areaFilter = new JComboBox<ComboItem>();
    private final JLabel summaryLabel = new JLabel(" ");
    private final JPanel pieHost = ChartView.host();
    private final JPanel barHost = ChartView.host();
    private final JPanel lineHost = ChartView.host();
    private JTabbedPane tabs;

    public ReportsFrame() {
        super(new BorderLayout(0, 8));
        UiTheme.page(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(toolbar(), BorderLayout.NORTH);
        this.tabs = tabs();
        add(tabs, BorderLayout.CENTER);
    }

    public void showChartsTab() {
        tabs.setSelectedIndex(4);
    }

    private JPanel toolbar() {
        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.setOpaque(false);
        JLabel title = new JLabel("Reports and analytics");
        title.setFont(UiTheme.HEADER);
        title.setForeground(UiTheme.PRIMARY);
        summaryLabel.setFont(UiTheme.BODY);
        summaryLabel.setForeground(UiTheme.TEXT);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setOpaque(false);
        JButton applyButton = UiTheme.primaryButton("Apply filter");
        JButton clearButton = UiTheme.neutralButton("Show all");
        JButton exportButton = UiTheme.accentButton("Export CSV");
        applyButton.addActionListener(event -> apply());
        clearButton.addActionListener(event -> showAll());
        exportButton.addActionListener(event -> export());
        filters.add(label("From"));
        filters.add(fromField);
        filters.add(label("To"));
        filters.add(toField);
        filters.add(label("Category"));
        filters.add(categoryFilter);
        filters.add(label("Area"));
        filters.add(areaFilter);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(applyButton);
        actions.add(clearButton);
        actions.add(exportButton);
        JPanel filterBlock = new JPanel(new BorderLayout());
        filterBlock.setOpaque(false);
        filterBlock.add(filters, BorderLayout.NORTH);
        filterBlock.add(actions, BorderLayout.SOUTH);

        north.add(title, BorderLayout.NORTH);
        north.add(filterBlock, BorderLayout.CENTER);
        north.add(summaryLabel, BorderLayout.SOUTH);
        return north;
    }

    private JTabbedPane tabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Collection records", table(recordsModel, true));
        tabs.addTab("By category", table(categoryModel, false));
        tabs.addTab("By area", table(areaModel, false));
        tabs.addTab("Monthly summary", table(monthModel, false));
        JPanel charts = new JPanel(new GridLayout(3, 1, 0, 8));
        charts.setOpaque(false);
        charts.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        charts.add(pieHost);
        charts.add(barHost);
        charts.add(lineHost);
        tabs.addTab("Charts", new JScrollPane(charts));
        return tabs;
    }

    private JScrollPane table(javax.swing.table.TableModel model, boolean collectionColumns) {
        JTable table = new JTable(model);
        UiTheme.styleTable(table);
        if (collectionColumns) {
            WasteCollectionFrame.sizeColumns(table);
        }
        return new JScrollPane(table);
    }

    public void display(List<WasteCollection> rows, List<NamedTotal> categories, List<NamedTotal> areas,
                        List<NamedTotal> months, List<WasteCategory> categoryChoices, List<CollectionArea> areaChoices) {
        fillFilters(categoryChoices, areaChoices);
        show(rows, categories, areas, months);
    }

    @Override
    public void refresh() throws SQLException {
        int categoryId = ComboBoxes.selectedId(categoryFilter);
        int areaId = ComboBoxes.selectedId(areaFilter);
        fillFilters(categoryService.findAll(), areaService.findAll());
        ComboBoxes.selectId(categoryFilter, categoryId);
        ComboBoxes.selectId(areaFilter, areaId);
        try {
            load(readFilter());
        } catch (ValidationException ex) {
            Dialogs.warn(this, ex.getMessage());
        }
    }

    private void apply() {
        try {
            load(readFilter());
        } catch (ValidationException ex) {
            Dialogs.warn(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, DatabaseConnection.connectionHint(ex));
        }
    }

    private void showAll() {
        fromField.setText("");
        toField.setText("");
        ComboBoxes.selectId(categoryFilter, 0);
        ComboBoxes.selectId(areaFilter, 0);
        apply();
    }

    private void load(CollectionFilter filter) throws ValidationException, SQLException {
        show(reportService.records(filter), reportService.byCategory(filter),
                reportService.byArea(filter), reportService.byMonth(filter));
    }

    private void show(List<WasteCollection> rows, List<NamedTotal> categories, List<NamedTotal> areas,
                      List<NamedTotal> months) {
        recordsModel.setRows(rows);
        categoryModel.setRows(categories);
        areaModel.setRows(areas);
        monthModel.setRows(months);
        BigDecimal completed = reportService.completedKilograms(rows);
        int pending = 0;
        for (WasteCollection row : rows) {
            if ("Pending".equals(row.getCollectionStatus())) {
                pending++;
            }
        }
        summaryLabel.setText("Records in this report: " + rows.size()
                + "    Completed waste: " + UiTheme.kilograms(completed) + " kg"
                + "    Pending records in this list: " + pending
                + "    Charts use this filter and skip pending kilograms.");
        ChartView.show(pieHost, pieChart.create("Waste collected by category", categories, ChartValue.KILOGRAMS));
        ChartView.show(barHost, barChart.create("Waste collected by area", areas, ChartValue.KILOGRAMS));
        ChartView.show(lineHost, lineChart.create("Monthly waste collection trend", months, ChartValue.KILOGRAMS));
    }

    private void fillFilters(List<WasteCategory> categories, List<CollectionArea> areas) {
        categoryFilter.removeAllItems();
        areaFilter.removeAllItems();
        categoryFilter.addItem(new ComboItem(0, "All categories"));
        areaFilter.addItem(new ComboItem(0, "All areas"));
        if (categories != null) {
            for (WasteCategory category : categories) {
                categoryFilter.addItem(new ComboItem(category.getCategoryId(), category.getCategoryName()));
            }
        }
        if (areas != null) {
            for (CollectionArea area : areas) {
                areaFilter.addItem(new ComboItem(area.getAreaId(), area.getAreaName()));
            }
        }
    }

    private CollectionFilter readFilter() throws ValidationException {
        CollectionFilter filter = new CollectionFilter();
        filter.setFromDate(ValidationUtil.optionalDate(fromField.getText(), "From date"));
        filter.setToDate(ValidationUtil.optionalDate(toField.getText(), "To date"));
        int categoryId = ComboBoxes.selectedId(categoryFilter);
        int areaId = ComboBoxes.selectedId(areaFilter);
        filter.setCategoryId(categoryId == 0 ? null : Integer.valueOf(categoryId));
        filter.setAreaId(areaId == 0 ? null : Integer.valueOf(areaId));
        return filter;
    }

    private void export() {
        if (recordsModel.getRowCount() == 0) {
            Dialogs.warn(this, "There are no collection rows to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export collection report");
        chooser.setSelectedFile(new java.io.File("waste_collection_report.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        String name = path.getFileName().toString().toLowerCase();
        if (!name.endsWith(".csv")) {
            path = path.resolveSibling(path.getFileName().toString() + ".csv");
        }
        try {
            CsvExporter.writeCollections(recordsModel.getRows(), path);
            Dialogs.info(this, "Report saved to " + path.toAbsolutePath());
        } catch (IOException ex) {
            Dialogs.error(this, "The CSV file could not be written. " + ex.getMessage());
        }
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.BODY);
        return label;
    }
}
