package com.wastemanagement.dao;

import com.wastemanagement.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Reads the users table for login. There is no user-registration screen. */
public class UserDAO {

    public StoredCredential findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, role, status "
                + "FROM users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                User user = new User(
                        result.getInt("user_id"),
                        result.getString("username"),
                        result.getString("full_name"),
                        result.getString("role"),
                        result.getString("status"));
                return new StoredCredential(user, result.getString("password_hash"));
            }
        }
    }
}
