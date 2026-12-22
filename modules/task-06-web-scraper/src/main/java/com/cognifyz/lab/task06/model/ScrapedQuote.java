package com.cognifyz.lab.task06.model;

import java.util.List;

/**
 * Structured representation of a quote block from {@code quotes.toscrape.com}.
 */
public record ScrapedQuote(
        String text,
        String author,
        List<String> tags
) {
    public ScrapedQuote {
        tags = List.copyOf(tags);
    }

    public String tagsJoined() {
        return String.join(", ", tags);
    }
}
