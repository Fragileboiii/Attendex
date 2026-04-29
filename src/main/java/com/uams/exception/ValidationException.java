package com.uams.exception;

/**
 * Thrown when input data is missing or invalid.
 * Examples: required fields that are null, empty, or whitespace-only;
 * duplicate entity IDs; or numeric values outside allowed ranges.
 */
public class ValidationException extends UAMSException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
