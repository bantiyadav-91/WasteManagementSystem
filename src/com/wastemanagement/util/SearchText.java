package com.wastemanagement.util;

/** Builds a LIKE pattern in which % and _ typed by the user are ordinary characters. */
public final class SearchText {

    private SearchText() {
    }

    public static String contains(String text) {
        String escaped = text.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
