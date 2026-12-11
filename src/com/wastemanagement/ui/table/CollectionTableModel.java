package com.wastemanagement.ui.table;

import com.wastemanagement.model.WasteCollection;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class CollectionTableModel extends AbstractTableModel {

    private final String[] columns = {
            "ID", "Date", "Area", "Category", "Quantity (kg)", "Collector", "Status", "Remarks"
    };
    private List<WasteCollection> rows = new ArrayList<WasteCollection>();

    public void setRows(List<WasteCollection> rows) {
        this.rows = rows == null ? new ArrayList<WasteCollection>() : rows;
        fireTableDataChanged();
    }

    public List<WasteCollection> getRows() {
        return rows;
    }

    public WasteCollection getAt(int row) {
        return rows.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        WasteCollection row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return Integer.valueOf(row.getCollectionId());
            case 1:
                return row.getCollectionDate().toString();
            case 2:
                return row.getAreaName();
            case 3:
                return row.getCategoryName();
            case 4:
                return row.getQuantityKg();
            case 5:
                return row.getCollectorName();
            case 6:
                return row.getCollectionStatus();
            case 7:
                return row.getRemarks() == null ? "" : row.getRemarks();
            default:
                return "";
        }
    }
}
