package com.wastemanagement.util;

/** One entry in a category or area combo box. id 0 means "all" in a filter. */
public final class ComboItem {

    private final int id;
    private final String label;
    private final boolean active;

    public ComboItem(int id, String label) {
        this(id, label, true);
    }

    public ComboItem(int id, String label, boolean active) {
        this.id = id;
        this.label = label;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return label;
    }
}
