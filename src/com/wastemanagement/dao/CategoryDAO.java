package com.wastemanagement.dao;

import com.wastemanagement.model.WasteCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private static final String SELECT = "SELECT category_id, category_name, description, waste_type, recycling_status "
            + "FROM waste_categories ";

    public List<WasteCategory> findAll() throws SQLException {
        String sql = SELECT + "ORDER BY category_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return readAll(result);
        }
    }

    public List<WasteCategory> searchByName(String likePattern) throws SQLException {
        String sql = SELECT + "WHERE category_name LIKE ? ESCAPE '\\\\' ORDER BY category_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, likePattern);
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    public WasteCategory findById(Connection connection, int categoryId) throws SQLException {
        String sql = SELECT + "WHERE category_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, categoryId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return map(result);
            }
        }
    }

    public int insert(WasteCategory category) throws SQLException {
        String sql = "INSERT INTO waste_categories (category_name, description, waste_type, recycling_status) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, category);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        }
    }

    public void update(WasteCategory category) throws SQLException {
        String sql = "UPDATE waste_categories SET category_name = ?, description = ?, waste_type = ?, "
                + "recycling_status = ? WHERE category_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, category);
            statement.setInt(5, category.getCategoryId());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("That category was not found.");
            }
        }
    }

    public void delete(int categoryId) throws SQLException {
        String sql = "DELETE FROM waste_categories WHERE category_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, categoryId);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("That category was not found.");
            }
        }
    }

    private void bind(PreparedStatement statement, WasteCategory category) throws SQLException {
        statement.setString(1, category.getCategoryName());
        if (category.getDescription() == null) {
            statement.setNull(2, java.sql.Types.VARCHAR);
        } else {
            statement.setString(2, category.getDescription());
        }
        statement.setString(3, category.getWasteType());
        statement.setString(4, category.getRecyclingStatus());
    }

    private List<WasteCategory> readAll(ResultSet result) throws SQLException {
        List<WasteCategory> rows = new ArrayList<WasteCategory>();
        while (result.next()) {
            rows.add(map(result));
        }
        return rows;
    }

    private WasteCategory map(ResultSet result) throws SQLException {
        WasteCategory category = new WasteCategory();
        category.setCategoryId(result.getInt("category_id"));
        category.setCategoryName(result.getString("category_name"));
        category.setDescription(result.getString("description"));
        category.setWasteType(result.getString("waste_type"));
        category.setRecyclingStatus(result.getString("recycling_status"));
        return category;
    }
}
