package com.wastemanagement.ui.table;

import com.wastemanagement.model.NamedTotal;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class SummaryTableModel extends AbstractTableModel {

    private final String firstColumn;
    private List<NamedTotal> rows = new ArrayList<NamedTotal>();

    public SummaryTableModel(String firstColumn) {
        this.firstColumn = firstColumn;
    }

    public void setRows(List<NamedTotal> rows) {
        this.rows = rows == null ? new ArrayList<NamedTotal>() : rows;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return 3;
    }

    @Override
    public String getColumnName(int column) {
        switch (column) {
            case 0:
                return firstColumn;
            case 1:
                return "Records";
            default:
                return "Quantity (kg)";
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        NamedTotal row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return row.getName();
            case 1:
                return Integer.valueOf(row.getRecords());
            default:
                return row.getKilograms();
        }
    }
}
