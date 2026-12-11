package com.wastemanagement.ui;

import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.util.ComboItem;

import javax.swing.JComboBox;

public final class ComboBoxes {

    private ComboBoxes() {
    }

    public static int selectedId(JComboBox<ComboItem> combo) {
        Object selected = combo.getSelectedItem();
        if (!(selected instanceof ComboItem)) {
            return 0;
        }
        return ((ComboItem) selected).getId();
    }

    public static void selectId(JComboBox<ComboItem> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    public static ComboItem require(JComboBox<ComboItem> combo, String label) throws ValidationException {
        Object selected = combo.getSelectedItem();
        if (!(selected instanceof ComboItem) || ((ComboItem) selected).getId() <= 0) {
            throw new ValidationException("Select " + label + ".");
        }
        return (ComboItem) selected;
    }
}
