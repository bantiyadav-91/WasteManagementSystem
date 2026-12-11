package com.wastemanagement.exception;

/** A form value or a business rule failed. The message is safe to show to the user. */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
