package com.wastemanagement.model;

/**
 * One row of waste_categories. Fields stay private and are read through getters.
 */
public class WasteCategory {

    private int categoryId;
    private String categoryName;
    private String description;
    private String wasteType;
    private String recyclingStatus;

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWasteType() {
        return wasteType;
    }

    public void setWasteType(String wasteType) {
        this.wasteType = wasteType;
    }

    public String getRecyclingStatus() {
        return recyclingStatus;
    }

    public void setRecyclingStatus(String recyclingStatus) {
        this.recyclingStatus = recyclingStatus;
    }
}
