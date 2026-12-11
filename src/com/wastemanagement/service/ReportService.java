package com.wastemanagement.service;

import com.wastemanagement.dao.CollectionDAO;
import com.wastemanagement.dao.ReportDAO;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.CollectionFilter;
import com.wastemanagement.model.DashboardSummary;
import com.wastemanagement.model.NamedTotal;
import com.wastemanagement.model.WasteCollection;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();
    private final CollectionDAO collectionDAO = new CollectionDAO();

    public DashboardSummary dashboard() throws SQLException {
        return reportDAO.loadSummary();
    }

    public List<NamedTotal> byCategory(CollectionFilter filter) throws SQLException {
        return reportDAO.kilogramsByCategory(filter);
    }

    public List<NamedTotal> byArea(CollectionFilter filter) throws SQLException {
        return reportDAO.kilogramsByArea(filter);
    }

    public List<NamedTotal> byMonth(CollectionFilter filter) throws SQLException {
        return reportDAO.kilogramsByMonth(filter);
    }

    public List<WasteCollection> records(CollectionFilter filter) throws ValidationException, SQLException {
        if (filter.getFromDate() != null && filter.getToDate() != null
                && filter.getFromDate().isAfter(filter.getToDate())) {
            throw new ValidationException("The From date cannot be after the To date.");
        }
        return collectionDAO.search(filter);
    }

    public BigDecimal completedKilograms(List<WasteCollection> rows) {
        BigDecimal total = BigDecimal.ZERO;
        for (WasteCollection row : rows) {
            if (!"Pending".equals(row.getCollectionStatus())) {
                total = total.add(row.getQuantityKg());
            }
        }
        return total;
    }
}
