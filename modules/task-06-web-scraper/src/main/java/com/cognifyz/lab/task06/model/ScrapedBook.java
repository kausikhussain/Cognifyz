package com.cognifyz.lab.task06.model;

/**
 * Structured representation of a book card from {@code books.toscrape.com}.
 */
public record ScrapedBook(
        String title,
        String price,
        double priceValue,
        String rating,
        int ratingValue,
        String availability,
        String detailUrl
) {
}
