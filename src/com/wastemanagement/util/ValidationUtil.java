package com.wastemanagement.util;

import com.wastemanagement.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Checks form values before any SQL is sent. */
public final class ValidationUtil {

    private static final BigDecimal MAX_QUANTITY = new BigDecimal("100000");
    private static final LocalDate EARLIEST = LocalDate.of(2020, 1, 1);

    private ValidationUtil() {
    }

    public static String requireText(String value, String label, int min, int max) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new ValidationException(label + " is required.");
        }
        if (text.length() < min || text.length() > max) {
            throw new ValidationException(label + " must be between " + min + " and " + max + " characters.");
        }
        return text;
    }

    public static String optionalText(String value, String label, int max) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > max) {
            throw new ValidationException(label + " must be at most " + max + " characters.");
        }
        return text;
    }

    public static String requirePersonName(String value, String label) throws ValidationException {
        String text = requireText(value, label, 3, 100);
        if (!text.matches("[A-Za-z][A-Za-z .'-]*")) {
            throw new ValidationException(label + " may contain only letters, spaces, dots, hyphens and apostrophes.");
        }
        return text;
    }

    public static String requirePhone(String value) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (!text.matches("[6-9][0-9]{9}")) {
            throw new ValidationException("Contact number must be a 10-digit mobile number starting with 6, 7, 8 or 9.");
        }
        return text;
    }

    // REPORT:START quantity-check
    public static BigDecimal requireQuantity(String value) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new ValidationException("Waste quantity is required.");
        }
        BigDecimal quantity;
        try {
            quantity = new BigDecimal(text);
        } catch (NumberFormatException ex) {
            throw new ValidationException("Waste quantity must be a number, for example 125.50.");
        }
        if (quantity.scale() > 2) {
            throw new ValidationException("Waste quantity can have at most two decimal places.");
        }
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Waste quantity must be greater than zero.");
        }
        if (quantity.compareTo(MAX_QUANTITY) > 0) {
            throw new ValidationException("Waste quantity cannot be more than 100000 kg.");
        }
        return quantity;
    }
    // REPORT:END quantity-check

    public static LocalDate requireCollectionDate(String value) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new ValidationException("Collection date is required.");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Collection date must use the format yyyy-MM-dd.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("Collection date cannot be in the future.");
        }
        if (date.isBefore(EARLIEST)) {
            throw new ValidationException("Collection date cannot be earlier than 2020-01-01.");
        }
        return date;
    }

    public static LocalDate optionalDate(String value, String label) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            throw new ValidationException(label + " must use the format yyyy-MM-dd.");
        }
    }
}
