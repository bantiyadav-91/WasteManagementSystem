package com.wastemanagement.dao;

import com.wastemanagement.model.User;

/** Login row. The hash is compared once and is not stored in the session. */
public final class StoredCredential {

    private final User user;
    private final String passwordHash;

    public StoredCredential(User user, String passwordHash) {
        this.user = user;
        this.passwordHash = passwordHash;
    }

    public User getUser() {
        return user;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
