package com.wastemanagement.model;

import java.math.BigDecimal;

/** A labelled total used by dashboard cards, report tables and charts. */
public class NamedTotal {

    private final String name;
    private final BigDecimal kilograms;
    private final int records;

    public NamedTotal(String name, BigDecimal kilograms, int records) {
        this.name = name;
        this.kilograms = kilograms;
        this.records = records;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getKilograms() {
        return kilograms;
    }

    public int getRecords() {
        return records;
    }
}
