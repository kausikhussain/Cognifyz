package com.cognifyz.lab.task06.model;

import java.util.List;

/**
 * Result bundle produced by a scraping operation.
 */
public record ScrapeResult(
        String sourceUrl,
        String modeLabel,
        String extractionRule,
        int pagesFetched,
        ScrapeTable table,
        List<String> warnings
) {
    public ScrapeResult {
        warnings = List.copyOf(warnings);
    }
}
