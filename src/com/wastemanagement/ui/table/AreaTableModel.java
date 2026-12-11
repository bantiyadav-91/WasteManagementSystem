package com.wastemanagement.ui.table;

import com.wastemanagement.model.CollectionArea;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class AreaTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Area ID", "Area Name", "Location", "Ward No.", "Responsible Person", "Contact Number", "Status"
    };
    private List<CollectionArea> rows = new ArrayList<CollectionArea>();

    public void setRows(List<CollectionArea> rows) {
        this.rows = rows == null ? new ArrayList<CollectionArea>() : rows;
        fireTableDataChanged();
    }

    public CollectionArea getAt(int row) {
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
        CollectionArea row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return Integer.valueOf(row.getAreaId());
            case 1:
                return row.getAreaName();
            case 2:
                return row.getLocation();
            case 3:
                return row.getWardNumber();
            case 4:
                return row.getResponsiblePerson();
            case 5:
                return row.getContactNumber();
            case 6:
                return row.getStatus();
            default:
                return "";
        }
    }
}
