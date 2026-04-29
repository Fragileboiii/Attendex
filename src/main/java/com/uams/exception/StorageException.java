package com.uams.exception;

/**
 * Thrown when a persistence operation fails.
 * Examples: JDBC connection errors, SQL execution failures, CSV read/write
 * errors, or any other I/O problem encountered by a StorageManager implementation.
 */
public class StorageException extends UAMSException {
    public StorageException(String message) { super(message); }
    public StorageException(String message, Throwable cause) { super(message, cause); }
}
