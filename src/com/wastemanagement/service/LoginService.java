package com.wastemanagement.service;

import com.wastemanagement.dao.StoredCredential;
import com.wastemanagement.dao.UserDAO;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.User;
import com.wastemanagement.util.PasswordUtil;

import java.sql.SQLException;

public class LoginService {

    private final UserDAO userDAO = new UserDAO();

    // REPORT:START login-check
    public User login(String username, String password) throws ValidationException, SQLException {
        String name = username == null ? "" : username.trim();
        if (name.isEmpty() || password == null || password.isEmpty()) {
            throw new ValidationException("Username and password are required.");
        }
        StoredCredential stored = userDAO.findByUsername(name);
        String givenHash = PasswordUtil.hashPassword(password);
        if (stored == null || !PasswordUtil.matches(stored.getPasswordHash(), givenHash)) {
            throw new ValidationException("Invalid username or password.");
        }
        if (!"Active".equals(stored.getUser().getStatus())) {
            throw new ValidationException("This account is inactive. Please contact the administrator.");
        }
        return stored.getUser();
    }
    // REPORT:END login-check
}
