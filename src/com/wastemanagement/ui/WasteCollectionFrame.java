package com.wastemanagement.ui;

import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.CollectionArea;
import com.wastemanagement.model.CollectionFilter;
import com.wastemanagement.model.WasteCategory;
import com.wastemanagement.model.WasteCollection;
import com.wastemanagement.service.AreaService;
import com.wastemanagement.service.CategoryService;
import com.wastemanagement.service.CollectionService;
import com.wastemanagement.ui.table.CollectionTableModel;
import com.wastemanagement.util.ComboItem;
import com.wastemanagement.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** The operational screen: record a collection against an area and a category. */
public class WasteCollectionFrame extends JPanel implements Refreshable {

    private final CollectionService collectionService = new CollectionService();
    private final CategoryService categoryService = new CategoryService();
    private final AreaService areaService = new AreaService();
    private final CollectionTableModel tableModel = new CollectionTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<ComboItem> areaCombo = new JComboBox<ComboItem>();
    private final JComboBox<ComboItem> categoryCombo = new JComboBox<ComboItem>();
    private final JTextField quantityField = new JTextField(8);
    private final JTextField collectorField = new JTextField(14);
    private final JComboBox<String> statusCombo = new JComboBox<String>(new String[]{"Pending", "Collected", "Processed"});
    private final JTextField remarksField = new JTextField(18);
    private final JTextField fromField = new JTextField(10);
    private final JTextField toField = new JTextField(10);
    private final JComboBox<ComboItem> areaFilter = new JComboBox<ComboItem>();
    private final JComboBox<ComboItem> categoryFilter = new JComboBox<ComboItem>();
    private int editingId;

    public WasteCollectionFrame() {
        super(new BorderLayout(0, 8));
        UiTheme.page(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(form(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        UiTheme.styleTable(table);
        sizeColumns(table);
        statusCombo.setSelectedItem("Collected");
        table.getSelectionModel().addListSelectionListener(this::onSelect);
    }

    private JPanel form() {
        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        JLabel title = new JLabel("Waste collections");
        title.setFont(UiTheme.HEADER);
        title.setForeground(UiTheme.PRIMARY);
        JLabel hint = new JLabel("Date format yyyy-MM-dd. Quantity must be a positive number of kilograms.");
        hint.setFont(UiTheme.SMALL);
        hint.setForeground(UiTheme.MUTED);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(UiTheme.CARD);
        fields.setBorder(UiTheme.cardBorder());
        fields.add(label("Collection date"), gbc(0, 0));
        fields.add(dateField, gbc(1, 0));
        fields.add(label("Area"), gbc(2, 0));
        fields.add(areaCombo, gbc(3, 0));
        fields.add(label("Category"), gbc(0, 1));
        fields.add(categoryCombo, gbc(1, 1));
        fields.add(label("Quantity (kg)"), gbc(2, 1));
        fields.add(quantityField, gbc(3, 1));
        fields.add(label("Collector name"), gbc(0, 2));
        fields.add(collectorField, gbc(1, 2));
        fields.add(label("Status"), gbc(2, 2));
        fields.add(statusCombo, gbc(3, 2));
        fields.add(label("Remarks"), gbc(0, 3));
        GridBagConstraints remarks = gbc(1, 3);
        remarks.gridwidth = 3;
        fields.add(remarksField, remarks);

        JButton addButton = UiTheme.primaryButton("Add");
        JButton updateButton = UiTheme.accentButton("Update");
        JButton deleteButton = UiTheme.dangerButton("Delete");
        JButton clearButton = UiTheme.neutralButton("Clear");
        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteRecord());
        clearButton.addActionListener(event -> clearForm());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        GridBagConstraints span = gbc(0, 4);
        span.gridwidth = 4;
        fields.add(buttons, span);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setOpaque(false);
        JButton searchButton = UiTheme.neutralButton("Search");
        JButton showAllButton = UiTheme.neutralButton("Show all");
        searchButton.addActionListener(event -> search());
        showAllButton.addActionListener(event -> showAll());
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
        actions.add(searchButton);
        actions.add(showAllButton);
        JPanel filterBlock = new JPanel(new BorderLayout());
        filterBlock.setOpaque(false);
        filterBlock.add(filters, BorderLayout.NORTH);
        filterBlock.add(actions, BorderLayout.SOUTH);

        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(hint, BorderLayout.SOUTH);
        north.add(titles, BorderLayout.NORTH);
        north.add(fields, BorderLayout.CENTER);
        north.add(filterBlock, BorderLayout.SOUTH);
        return north;
    }

    public void display(List<WasteCollection> rows, List<WasteCategory> categories, List<CollectionArea> areas) {
        fillCombos(categories, areas);
        tableModel.setRows(rows);
        clearForm();
    }

    public void selectFirstRow() {
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    /** Keep area and category names readable. The remarks column takes the remaining width. */
    public static void sizeColumns(JTable table) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        int[] widths = {48, 100, 150, 120, 110, 130, 96};
        int count = Math.min(widths.length, table.getColumnCount());
        for (int index = 0; index < count; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
            table.getColumnModel().getColumn(index).setMinWidth(widths[index] - 8);
        }
    }

    @Override
    public void refresh() throws SQLException {
        int areaId = ComboBoxes.selectedId(areaFilter);
        int categoryId = ComboBoxes.selectedId(categoryFilter);
        fillCombos(categoryService.findAll(), areaService.findAll());
        ComboBoxes.selectId(areaFilter, areaId);
        ComboBoxes.selectId(categoryFilter, categoryId);
        try {
            tableModel.setRows(collectionService.search(readFilter()));
        } catch (ValidationException ex) {
            tableModel.setRows(collectionService.findAll());
        }
    }

    private void fillCombos(List<WasteCategory> categories, List<CollectionArea> areas) {
        areaCombo.removeAllItems();
        categoryCombo.removeAllItems();
        areaFilter.removeAllItems();
        categoryFilter.removeAllItems();
        areaFilter.addItem(new ComboItem(0, "All areas"));
        categoryFilter.addItem(new ComboItem(0, "All categories"));
        for (CollectionArea area : areas) {
            String label = area.isActive() ? area.getAreaName() : area.getAreaName() + " (Inactive)";
            ComboItem item = new ComboItem(area.getAreaId(), label, area.isActive());
            areaCombo.addItem(item);
            areaFilter.addItem(item);
        }
        for (WasteCategory category : categories) {
            ComboItem item = new ComboItem(category.getCategoryId(), category.getCategoryName());
            categoryCombo.addItem(item);
            categoryFilter.addItem(item);
        }
    }

    private void onSelect(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) {
            return;
        }
        WasteCollection row = tableModel.getAt(table.convertRowIndexToModel(table.getSelectedRow()));
        editingId = row.getCollectionId();
        dateField.setText(row.getCollectionDate().toString());
        quantityField.setText(row.getQuantityKg().toPlainString());
        collectorField.setText(row.getCollectorName());
        remarksField.setText(row.getRemarks() == null ? "" : row.getRemarks());
        statusCombo.setSelectedItem(row.getCollectionStatus());
        ComboBoxes.selectId(areaCombo, row.getAreaId());
        ComboBoxes.selectId(categoryCombo, row.getCategoryId());
    }

    private void save(boolean update) {
        run(() -> {
            WasteCollection item = readForm(update ? editingId : 0);
            if (update) {
                collectionService.update(item);
            } else {
                collectionService.add(item);
            }
            refresh();
            clearForm();
            Dialogs.info(this, update ? "Collection updated." : "Collection record added.");
        });
    }

    private void deleteRecord() {
        if (editingId <= 0) {
            Dialogs.warn(this, "Select a collection record before deleting it.");
            return;
        }
        if (!Dialogs.confirm(this, "Delete this collection record?")) {
            return;
        }
        int id = editingId;
        run(() -> {
            collectionService.delete(id);
            refresh();
            clearForm();
            Dialogs.info(this, "Collection record deleted.");
        });
    }

    private void search() {
        run(() -> {
            tableModel.setRows(collectionService.search(readFilter()));
            clearForm();
        });
    }

    private void showAll() {
        fromField.setText("");
        toField.setText("");
        ComboBoxes.selectId(areaFilter, 0);
        ComboBoxes.selectId(categoryFilter, 0);
        run(() -> {
            tableModel.setRows(collectionService.findAll());
            clearForm();
        });
    }

    private WasteCollection readForm(int id) throws ValidationException {
        WasteCollection item = new WasteCollection();
        item.setCollectionId(id);
        item.setCollectionDate(ValidationUtil.requireCollectionDate(dateField.getText()));
        item.setAreaId(ComboBoxes.require(areaCombo, "a collection area").getId());
        item.setCategoryId(ComboBoxes.require(categoryCombo, "a waste category").getId());
        item.setQuantityKg(ValidationUtil.requireQuantity(quantityField.getText()));
        item.setCollectorName(collectorField.getText());
        item.setCollectionStatus(String.valueOf(statusCombo.getSelectedItem()));
        item.setRemarks(remarksField.getText());
        return item;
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

    private void clearForm() {
        editingId = 0;
        dateField.setText(LocalDate.now().toString());
        quantityField.setText("");
        collectorField.setText("");
        remarksField.setText("");
        statusCombo.setSelectedItem("Collected");
        if (areaCombo.getItemCount() > 0) {
            areaCombo.setSelectedIndex(0);
        }
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
        table.clearSelection();
    }

    private void run(Work work) {
        try {
            work.run();
        } catch (ValidationException ex) {
            Dialogs.warn(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, DatabaseConnection.connectionHint(ex));
        }
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.BODY);
        return label;
    }

    private GridBagConstraints gbc(int x, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.weightx = x % 2 == 1 ? 1 : 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    private interface Work {
        void run() throws ValidationException, SQLException;
    }
}
