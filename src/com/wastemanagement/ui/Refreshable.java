package com.wastemanagement.ui;

import java.sql.SQLException;

/** A screen that reloads its tables and charts from MySQL. */
public interface Refreshable {

    void refresh() throws SQLException;
}
