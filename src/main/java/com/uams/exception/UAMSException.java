package com.uams.exception;

/** Base unchecked exception for all UAMS-specific errors. */
public class UAMSException extends RuntimeException {
    public UAMSException(String message) { super(message); }
    public UAMSException(String message, Throwable cause) { super(message, cause); }
}
