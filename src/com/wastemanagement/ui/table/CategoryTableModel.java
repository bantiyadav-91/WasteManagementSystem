package com.wastemanagement.ui.table;

import com.wastemanagement.model.WasteCategory;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class CategoryTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Category ID", "Category Name", "Description", "Waste Type", "Recycling Status"
    };
    private List<WasteCategory> rows = new ArrayList<WasteCategory>();

    public void setRows(List<WasteCategory> rows) {
        this.rows = rows == null ? new ArrayList<WasteCategory>() : rows;
        fireTableDataChanged();
    }

    public WasteCategory getAt(int row) {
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
        WasteCategory row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return Integer.valueOf(row.getCategoryId());
            case 1:
                return row.getCategoryName();
            case 2:
                return row.getDescription() == null ? "" : row.getDescription();
            case 3:
                return row.getWasteType();
            case 4:
                return row.getRecyclingStatus();
            default:
                return "";
        }
    }
}
