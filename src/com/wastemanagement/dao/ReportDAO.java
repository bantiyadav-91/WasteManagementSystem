package com.wastemanagement.dao;

import com.wastemanagement.model.CollectionFilter;
import com.wastemanagement.model.DashboardSummary;
import com.wastemanagement.model.NamedTotal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportDAO {

    private static final DateTimeFormatter MONTH_LABEL =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    public DashboardSummary loadSummary() throws SQLException {
        DashboardSummary summary = new DashboardSummary();
        try (Connection connection = DatabaseConnection.getConnection()) {
            summary.setAreaCount(scalarInt(connection, "SELECT COUNT(*) FROM collection_areas"));
            summary.setRecordCount(scalarInt(connection, "SELECT COUNT(*) FROM waste_collections"));
            summary.setPendingCount(scalarInt(connection,
                    "SELECT COUNT(*) FROM waste_collections WHERE collection_status = 'Pending'"));
            summary.setCompletedCount(scalarInt(connection,
                    "SELECT COUNT(*) FROM waste_collections WHERE collection_status IN ('Collected', 'Processed')"));
            summary.setCollectedKg(scalarDecimal(connection,
                    "SELECT COALESCE(SUM(quantity_kg), 0) FROM waste_collections "
                            + "WHERE collection_status IN ('Collected', 'Processed')"));
        }
        return summary;
    }

    public List<NamedTotal> kilogramsByCategory(CollectionFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT cat.category_name AS label, COALESCE(SUM(wc.quantity_kg), 0) AS total_kg, ");
        sql.append("COUNT(wc.collection_id) AS record_count ");
        sql.append("FROM waste_categories cat ");
        sql.append("LEFT JOIN waste_collections wc ON wc.category_id = cat.category_id ");
        sql.append("AND wc.collection_status IN ('Collected', 'Processed') ");
        List<Object> parameters = new ArrayList<Object>();
        if (hasNarrowingFilter(filter)) {
            sql.append("WHERE 1 = 1");
            CollectionDAO.appendFilter(sql, parameters, filter, false);
        }
        sql.append(" GROUP BY cat.category_id, cat.category_name ");
        sql.append("ORDER BY total_kg DESC, cat.category_name");
        return queryTotals(sql.toString(), parameters, false);
    }

    public List<NamedTotal> kilogramsByArea(CollectionFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ca.area_name AS label, COALESCE(SUM(wc.quantity_kg), 0) AS total_kg, ");
        sql.append("COUNT(wc.collection_id) AS record_count ");
        sql.append("FROM collection_areas ca ");
        sql.append("LEFT JOIN waste_collections wc ON wc.area_id = ca.area_id ");
        sql.append("AND wc.collection_status IN ('Collected', 'Processed') ");
        List<Object> parameters = new ArrayList<Object>();
        if (hasNarrowingFilter(filter)) {
            sql.append("WHERE 1 = 1");
            CollectionDAO.appendFilter(sql, parameters, filter, false);
        }
        sql.append(" GROUP BY ca.area_id, ca.area_name ");
        sql.append("ORDER BY total_kg DESC, ca.area_name");
        return queryTotals(sql.toString(), parameters, false);
    }

    public List<NamedTotal> kilogramsByMonth(CollectionFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DATE_FORMAT(wc.collection_date, '%Y-%m') AS label, ");
        sql.append("COALESCE(SUM(wc.quantity_kg), 0) AS total_kg, COUNT(*) AS record_count ");
        sql.append("FROM waste_collections wc WHERE wc.collection_status IN ('Collected', 'Processed')");
        List<Object> parameters = new ArrayList<Object>();
        CollectionDAO.appendFilter(sql, parameters, filter, false);
        sql.append(" GROUP BY DATE_FORMAT(wc.collection_date, '%Y-%m') ORDER BY label");
        return queryTotals(sql.toString(), parameters, true);
    }

    private boolean hasNarrowingFilter(CollectionFilter filter) {
        return filter != null && (filter.getFromDate() != null || filter.getToDate() != null
                || filter.getCategoryId() != null || filter.getAreaId() != null);
    }

    private List<NamedTotal> queryTotals(String sql, List<Object> parameters, boolean monthLabels) throws SQLException {
        List<NamedTotal> rows = new ArrayList<NamedTotal>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            CollectionDAO.bindParameters(statement, parameters);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String label = result.getString("label");
                    if (monthLabels && label != null) {
                        label = YearMonth.parse(label).format(MONTH_LABEL);
                    }
                    BigDecimal kilograms = result.getBigDecimal("total_kg").setScale(2, RoundingMode.HALF_UP);
                    rows.add(new NamedTotal(label, kilograms, result.getInt("record_count")));
                }
            }
        }
        return rows;
    }

    private int scalarInt(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private BigDecimal scalarDecimal(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getBigDecimal(1).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
