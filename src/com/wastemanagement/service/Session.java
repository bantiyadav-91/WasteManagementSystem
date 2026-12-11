package com.wastemanagement.service;

import com.wastemanagement.model.User;

/** Holds the user who is signed in. There is only one desktop session. */
public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static void start(User user) {
        currentUser = user;
    }

    public static User currentUser() {
        return currentUser;
    }

    public static void clear() {
        currentUser = null;
    }
}
