package com.wastemanagement.dao;

import com.wastemanagement.model.CollectionFilter;
import com.wastemanagement.model.WasteCollection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CollectionDAO {

    private static final String SELECT = "SELECT wc.collection_id, wc.collection_date, wc.area_id, ca.area_name, "
            + "wc.category_id, cat.category_name, wc.quantity_kg, wc.collector_name, "
            + "wc.collection_status, wc.remarks "
            + "FROM waste_collections wc "
            + "INNER JOIN collection_areas ca ON ca.area_id = wc.area_id "
            + "INNER JOIN waste_categories cat ON cat.category_id = wc.category_id ";

    public List<WasteCollection> findAll() throws SQLException {
        return search(new CollectionFilter());
    }

    public List<WasteCollection> search(CollectionFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        sql.append("WHERE 1 = 1");
        List<Object> parameters = new ArrayList<Object>();
        appendFilter(sql, parameters, filter, false);
        sql.append(" ORDER BY wc.collection_date DESC, wc.collection_id DESC");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParameters(statement, parameters);
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    // REPORT:START collection-insert
    public void insert(Connection connection, WasteCollection item) throws SQLException {
        String sql = "INSERT INTO waste_collections (collection_date, area_id, category_id, quantity_kg, "
                + "collector_name, collection_status, remarks) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, item);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setCollectionId(keys.getInt(1));
                }
            }
        }
    }
    // REPORT:END collection-insert

    public void update(Connection connection, WasteCollection item) throws SQLException {
        String sql = "UPDATE waste_collections SET collection_date = ?, area_id = ?, category_id = ?, "
                + "quantity_kg = ?, collector_name = ?, collection_status = ?, remarks = ? "
                + "WHERE collection_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, item);
            statement.setInt(8, item.getCollectionId());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("That collection record was not found.");
            }
        }
    }

    public Integer findAreaId(Connection connection, int collectionId) throws SQLException {
        String sql = "SELECT area_id FROM waste_collections WHERE collection_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, collectionId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return Integer.valueOf(result.getInt("area_id"));
            }
        }
    }

    public void delete(int collectionId) throws SQLException {
        String sql = "DELETE FROM waste_collections WHERE collection_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, collectionId);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("That collection record was not found.");
            }
        }
    }

    public static void appendFilter(StringBuilder sql, List<Object> parameters, CollectionFilter filter,
                                    boolean completedOnly) {
        if (completedOnly) {
            sql.append(" AND wc.collection_status IN ('Collected', 'Processed')");
        }
        if (filter == null) {
            return;
        }
        if (filter.getFromDate() != null) {
            sql.append(" AND wc.collection_date >= ?");
            parameters.add(Date.valueOf(filter.getFromDate()));
        }
        if (filter.getToDate() != null) {
            sql.append(" AND wc.collection_date <= ?");
            parameters.add(Date.valueOf(filter.getToDate()));
        }
        if (filter.getCategoryId() != null) {
            sql.append(" AND wc.category_id = ?");
            parameters.add(filter.getCategoryId());
        }
        if (filter.getAreaId() != null) {
            sql.append(" AND wc.area_id = ?");
            parameters.add(filter.getAreaId());
        }
    }

    public static void bindParameters(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            statement.setObject(i + 1, parameters.get(i));
        }
    }

    private void bind(PreparedStatement statement, WasteCollection item) throws SQLException {
        statement.setDate(1, Date.valueOf(item.getCollectionDate()));
        statement.setInt(2, item.getAreaId());
        statement.setInt(3, item.getCategoryId());
        statement.setBigDecimal(4, item.getQuantityKg());
        statement.setString(5, item.getCollectorName());
        statement.setString(6, item.getCollectionStatus());
        if (item.getRemarks() == null) {
            statement.setNull(7, Types.VARCHAR);
        } else {
            statement.setString(7, item.getRemarks());
        }
    }

    private List<WasteCollection> readAll(ResultSet result) throws SQLException {
        List<WasteCollection> rows = new ArrayList<WasteCollection>();
        while (result.next()) {
            rows.add(map(result));
        }
        return rows;
    }

    private WasteCollection map(ResultSet result) throws SQLException {
        WasteCollection item = new WasteCollection();
        item.setCollectionId(result.getInt("collection_id"));
        item.setCollectionDate(result.getDate("collection_date").toLocalDate());
        item.setAreaId(result.getInt("area_id"));
        item.setAreaName(result.getString("area_name"));
        item.setCategoryId(result.getInt("category_id"));
        item.setCategoryName(result.getString("category_name"));
        item.setQuantityKg(result.getBigDecimal("quantity_kg").setScale(2, RoundingMode.HALF_UP));
        item.setCollectorName(result.getString("collector_name"));
        item.setCollectionStatus(result.getString("collection_status"));
        item.setRemarks(result.getString("remarks"));
        return item;
    }
}
