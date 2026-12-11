package com.wastemanagement.ui;

import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.CollectionArea;
import com.wastemanagement.model.User;
import com.wastemanagement.service.AreaService;
import com.wastemanagement.ui.table.AreaTableModel;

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

/** Master data for wards and other collection points. */
public class AreaManagementFrame extends JPanel implements Refreshable {

    private final User user;
    private final AreaService service = new AreaService();
    private final AreaTableModel tableModel = new AreaTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField nameField = new JTextField(14);
    private final JTextField locationField = new JTextField(14);
    private final JTextField wardField = new JTextField(8);
    private final JTextField personField = new JTextField(14);
    private final JTextField phoneField = new JTextField(12);
    private final JComboBox<String> statusCombo = new JComboBox<String>(new String[]{"Active", "Inactive"});
    private final JTextField searchField = new JTextField(16);
    private final JLabel banner = new JLabel(" ");
    private final JButton addButton = UiTheme.primaryButton("Add");
    private final JButton updateButton = UiTheme.accentButton("Update");
    private final JButton deleteButton = UiTheme.dangerButton("Delete");
    private int editingId;

    public AreaManagementFrame(User user) {
        super(new BorderLayout(0, 8));
        this.user = user;
        UiTheme.page(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(form(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        UiTheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(this::onSelect);
        applyRole();
        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteArea());
    }

    private JPanel form() {
        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        JLabel title = new JLabel("Collection areas");
        title.setFont(UiTheme.HEADER);
        title.setForeground(UiTheme.PRIMARY);
        banner.setFont(UiTheme.SMALL);
        banner.setForeground(UiTheme.HIGHLIGHT);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(UiTheme.CARD);
        fields.setBorder(UiTheme.cardBorder());
        fields.add(label("Area name"), gbc(0, 0));
        fields.add(nameField, gbc(1, 0));
        fields.add(label("Location"), gbc(2, 0));
        fields.add(locationField, gbc(3, 0));
        fields.add(label("Ward number"), gbc(0, 1));
        fields.add(wardField, gbc(1, 1));
        fields.add(label("Responsible person"), gbc(2, 1));
        fields.add(personField, gbc(3, 1));
        fields.add(label("Contact number"), gbc(0, 2));
        fields.add(phoneField, gbc(1, 2));
        fields.add(label("Status"), gbc(2, 2));
        fields.add(statusCombo, gbc(3, 2));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        JButton clearButton = UiTheme.neutralButton("Clear");
        JButton searchButton = UiTheme.neutralButton("Search");
        JButton showAllButton = UiTheme.neutralButton("Show all");
        clearButton.addActionListener(event -> clearForm());
        searchButton.addActionListener(event -> search());
        showAllButton.addActionListener(event -> showAll());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(new JLabel("Search name"));
        buttons.add(searchField);
        buttons.add(searchButton);
        buttons.add(showAllButton);
        GridBagConstraints span = gbc(0, 3);
        span.gridwidth = 4;
        fields.add(buttons, span);

        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(banner, BorderLayout.SOUTH);
        north.add(titles, BorderLayout.NORTH);
        north.add(fields, BorderLayout.CENTER);
        return north;
    }

    public void display(List<CollectionArea> rows) {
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
        CollectionArea row = tableModel.getAt(table.convertRowIndexToModel(table.getSelectedRow()));
        editingId = row.getAreaId();
        nameField.setText(row.getAreaName());
        locationField.setText(row.getLocation());
        wardField.setText(row.getWardNumber());
        personField.setText(row.getResponsiblePerson());
        phoneField.setText(row.getContactNumber());
        statusCombo.setSelectedItem(row.getStatus());
    }

    private void save(boolean update) {
        run(() -> {
            CollectionArea area = readForm(update ? editingId : 0);
            if (update) {
                service.update(area);
            } else {
                service.add(area);
            }
            refresh();
            Dialogs.info(this, update ? "Area updated." : "Area added.");
        });
    }

    private void deleteArea() {
        if (editingId <= 0) {
            Dialogs.warn(this, "Select an area before deleting it.");
            return;
        }
        if (!Dialogs.confirm(this, "Delete this collection area?")) {
            return;
        }
        int id = editingId;
        run(() -> {
            service.delete(id);
            refresh();
            Dialogs.info(this, "Area deleted.");
        });
    }

    private void search() {
        run(() -> display(service.search(searchField.getText())));
    }

    private void showAll() {
        searchField.setText("");
        run(this::refresh);
    }

    private CollectionArea readForm(int id) {
        CollectionArea area = new CollectionArea();
        area.setAreaId(id);
        area.setAreaName(nameField.getText());
        area.setLocation(locationField.getText());
        area.setWardNumber(wardField.getText());
        area.setResponsiblePerson(personField.getText());
        area.setContactNumber(phoneField.getText());
        area.setStatus(String.valueOf(statusCombo.getSelectedItem()));
        return area;
    }

    private void clearForm() {
        editingId = 0;
        nameField.setText("");
        locationField.setText("");
        wardField.setText("");
        personField.setText("");
        phoneField.setText("");
        statusCombo.setSelectedIndex(0);
        table.clearSelection();
    }

    private void applyRole() {
        boolean admin = user.isAdmin();
        addButton.setEnabled(admin);
        updateButton.setEnabled(admin);
        deleteButton.setEnabled(admin);
        nameField.setEditable(admin);
        locationField.setEditable(admin);
        wardField.setEditable(admin);
        personField.setEditable(admin);
        phoneField.setEditable(admin);
        statusCombo.setEnabled(admin);
        banner.setText(admin
                ? "Administrator access: you can add, update and delete collection areas."
                : "Staff access: you can view and search. Only an administrator can change areas.");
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
