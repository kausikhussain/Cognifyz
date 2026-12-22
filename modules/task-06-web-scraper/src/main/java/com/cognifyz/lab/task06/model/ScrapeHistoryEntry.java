package com.cognifyz.lab.task06.model;

import java.time.LocalDateTime;

/**
 * Record of a scraping run kept in session history.
 */
public record ScrapeHistoryEntry(
        LocalDateTime timestamp,
        String sourceUrl,
        String modeLabel,
        String extractionRule,
        int pagesFetched,
        int rowsExtracted
) {
}
