package com.cognifyz.lab.task06.service;

/**
 * Raised when URL validation, SSRF protection, robots.txt policy, retrieval, or parsing fails.
 */
public class ScrapeException extends RuntimeException {
    public ScrapeException(String message) {
        super(message);
    }

    public ScrapeException(String message, Throwable cause) {
        super(message, cause);
    }
}
