package com.wastemanagement.dao;

import com.wastemanagement.model.CollectionArea;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AreaDAO {

    private static final String SELECT = "SELECT area_id, area_name, location, ward_number, responsible_person, "
            + "contact_number, status FROM collection_areas ";

    public List<CollectionArea> findAll() throws SQLException {
        String sql = SELECT + "ORDER BY area_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return readAll(result);
        }
    }

    public List<CollectionArea> searchByName(String likePattern) throws SQLException {
        String sql = SELECT + "WHERE area_name LIKE ? ESCAPE '\\\\' ORDER BY area_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, likePattern);
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    public CollectionArea findById(Connection connection, int areaId) throws SQLException {
        String sql = SELECT + "WHERE area_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, areaId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return map(result);
            }
        }
    }

    public int insert(CollectionArea area) throws SQLException {
        String sql = "INSERT INTO collection_areas (area_name, location, ward_number, responsible_person, "
                + "contact_number, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, area);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        }
    }

    public void update(CollectionArea area) throws SQLException {
        String sql = "UPDATE collection_areas SET area_name = ?, location = ?, ward_number = ?, "
                + "responsible_person = ?, contact_number = ?, status = ? WHERE area_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, area);
            statement.setInt(7, area.getAreaId());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("That collection area was not found.");
            }
        }
    }

    public void delete(int areaId) throws SQLException {
        String sql = "DELETE FROM collection_areas WHERE area_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, areaId);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("That collection area was not found.");
            }
        }
    }

    private void bind(PreparedStatement statement, CollectionArea area) throws SQLException {
        statement.setString(1, area.getAreaName());
        statement.setString(2, area.getLocation());
        statement.setString(3, area.getWardNumber());
        statement.setString(4, area.getResponsiblePerson());
        statement.setString(5, area.getContactNumber());
        statement.setString(6, area.getStatus());
    }

    private List<CollectionArea> readAll(ResultSet result) throws SQLException {
        List<CollectionArea> rows = new ArrayList<CollectionArea>();
        while (result.next()) {
            rows.add(map(result));
        }
        return rows;
    }

    private CollectionArea map(ResultSet result) throws SQLException {
        CollectionArea area = new CollectionArea();
        area.setAreaId(result.getInt("area_id"));
        area.setAreaName(result.getString("area_name"));
        area.setLocation(result.getString("location"));
        area.setWardNumber(result.getString("ward_number"));
        area.setResponsiblePerson(result.getString("responsible_person"));
        area.setContactNumber(result.getString("contact_number"));
        area.setStatus(result.getString("status"));
        return area;
    }
}
