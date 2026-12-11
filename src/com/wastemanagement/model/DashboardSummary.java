package com.wastemanagement.model;

import java.math.BigDecimal;

/**
 * The five figures shown on the dashboard.
 * collectedKg and completedCount ignore Pending records.
 */
public class DashboardSummary {

    private int areaCount;
    private int recordCount;
    private BigDecimal collectedKg = BigDecimal.ZERO;
    private int pendingCount;
    private int completedCount;

    public int getAreaCount() {
        return areaCount;
    }

    public void setAreaCount(int areaCount) {
        this.areaCount = areaCount;
    }

    public int getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(int recordCount) {
        this.recordCount = recordCount;
    }

    public BigDecimal getCollectedKg() {
        return collectedKg;
    }

    public void setCollectedKg(BigDecimal collectedKg) {
        this.collectedKg = collectedKg;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }
}
