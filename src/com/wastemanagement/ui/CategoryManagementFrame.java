package com.wastemanagement.ui;

import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.User;
import com.wastemanagement.model.WasteCategory;
import com.wastemanagement.service.CategoryService;
import com.wastemanagement.ui.table.CategoryTableModel;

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
import java.util.List;

/** Add, view, edit, delete and search waste categories. */
public class CategoryManagementFrame extends JPanel implements Refreshable {

    private static final String[] WASTE_TYPES = {
            "Biodegradable", "Non-Biodegradable", "Hazardous", "Mixed"
    };
    private static final String[] RECYCLING = {
            "Recyclable", "Partially Recyclable", "Non-Recyclable"
    };

    private final User user;
    private final CategoryService service = new CategoryService();
    private final CategoryTableModel tableModel = new CategoryTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField nameField = new JTextField(16);
    private final JTextField descriptionField = new JTextField(16);
    private final JComboBox<String> typeCombo = new JComboBox<String>(WASTE_TYPES);
    private final JComboBox<String> recyclingCombo = new JComboBox<String>(RECYCLING);
    private final JTextField searchField = new JTextField(16);
    private final JLabel banner = new JLabel(" ");
    private final JButton addButton = UiTheme.primaryButton("Add");
    private final JButton updateButton = UiTheme.accentButton("Update");
    private final JButton deleteButton = UiTheme.dangerButton("Delete");
    private int editingId;

    public CategoryManagementFrame(User user) {
        super(new BorderLayout(0, 8));
        this.user = user;
        UiTheme.page(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(header(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        UiTheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(this::onSelect);
        applyRole();
        addButton.addActionListener(event -> addCategory());
        updateButton.addActionListener(event -> updateCategory());
        deleteButton.addActionListener(event -> deleteCategory());
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        JLabel title = new JLabel("Waste categories");
        title.setFont(UiTheme.HEADER);
        title.setForeground(UiTheme.PRIMARY);
        banner.setFont(UiTheme.SMALL);
        banner.setForeground(UiTheme.HIGHLIGHT);
        header.add(title, BorderLayout.NORTH);
        header.add(banner, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.CARD);
        form.setBorder(UiTheme.cardBorder());
        form.add(label("Category name"), gbc(0, 0));
        form.add(nameField, gbc(1, 0));
        form.add(label("Waste type"), gbc(2, 0));
        form.add(typeCombo, gbc(3, 0));
        form.add(label("Description"), gbc(0, 1));
        form.add(descriptionField, gbc(1, 1));
        form.add(label("Recycling status"), gbc(2, 1));
        form.add(recyclingCombo, gbc(3, 1));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        JButton clearButton = UiTheme.neutralButton("Clear");
        clearButton.addActionListener(event -> clearForm());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        JButton searchButton = UiTheme.neutralButton("Search");
        JButton showAllButton = UiTheme.neutralButton("Show all");
        searchButton.addActionListener(event -> search());
        showAllButton.addActionListener(event -> showAll());
        buttons.add(new JLabel("Search name"));
        buttons.add(searchField);
        buttons.add(searchButton);
        buttons.add(showAllButton);
        GridBagConstraints span = gbc(0, 2);
        span.gridwidth = 4;
        form.add(buttons, span);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        return north;
    }

    public void display(List<WasteCategory> rows) {
        tableModel.setRows(rows);
        clearForm();
    }

    public void selectFirstRow() {
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    @Override
    public void refresh() throws SQLException {
        display(service.findAll());
    }

    private void onSelect(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) {
            return;
        }
        WasteCategory row = tableModel.getAt(table.convertRowIndexToModel(table.getSelectedRow()));
        editingId = row.getCategoryId();
        nameField.setText(row.getCategoryName());
        descriptionField.setText(row.getDescription() == null ? "" : row.getDescription());
        typeCombo.setSelectedItem(row.getWasteType());
        recyclingCombo.setSelectedItem(row.getRecyclingStatus());
    }

    private void addCategory() {
        run(() -> {
            service.add(readForm(0));
            refresh();
            Dialogs.info(this, "Category added.");
        });
    }

    private void updateCategory() {
        run(() -> {
            service.update(readForm(editingId));
            refresh();
            Dialogs.info(this, "Category updated.");
        });
    }

    private void deleteCategory() {
        if (editingId <= 0) {
            Dialogs.warn(this, "Select a category before deleting it.");
            return;
        }
        if (!Dialogs.confirm(this, "Delete this waste category?")) {
            return;
        }
        int id = editingId;
        run(() -> {
            service.delete(id);
            refresh();
            Dialogs.info(this, "Category deleted.");
        });
    }

    private void search() {
        run(() -> display(service.search(searchField.getText())));
    }

    private void showAll() {
        searchField.setText("");
        run(this::refresh);
    }

    private WasteCategory readForm(int id) throws ValidationException {
        WasteCategory category = new WasteCategory();
        category.setCategoryId(id);
        category.setCategoryName(nameField.getText());
        category.setDescription(descriptionField.getText());
        category.setWasteType(String.valueOf(typeCombo.getSelectedItem()));
        category.setRecyclingStatus(String.valueOf(recyclingCombo.getSelectedItem()));
        return category;
    }

    private void clearForm() {
        editingId = 0;
        nameField.setText("");
        descriptionField.setText("");
        typeCombo.setSelectedIndex(0);
        recyclingCombo.setSelectedIndex(0);
        table.clearSelection();
    }

    private void applyRole() {
        boolean admin = user.isAdmin();
        addButton.setEnabled(admin);
        updateButton.setEnabled(admin);
        deleteButton.setEnabled(admin);
        nameField.setEditable(admin);
        descriptionField.setEditable(admin);
        typeCombo.setEnabled(admin);
        recyclingCombo.setEnabled(admin);
        banner.setText(admin
                ? "Administrator access: you can add, update and delete categories."
                : "Staff access: you can view and search. Only an administrator can change categories.");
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
