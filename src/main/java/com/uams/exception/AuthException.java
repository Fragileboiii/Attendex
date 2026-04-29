package com.uams.exception;

/**
 * Thrown when authentication or authorization fails.
 * Examples: invalid credentials, insufficient role, locked account, or
 * an invalidated session is used after logout.
 */
public class AuthException extends UAMSException {
    public AuthException(String message) { super(message); }
    public AuthException(String message, Throwable cause) { super(message, cause); }
}
