package com.cognifyz.lab.task05;

/**
 * Thrown when persistent JSON storage cannot be read, parsed, or written safely.
 */
public class StorageException extends RuntimeException {
    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
