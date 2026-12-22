package com.cognifyz.lab.task06.parser;

import com.cognifyz.lab.task06.model.ScrapedBook;
import com.cognifyz.lab.task06.model.ScrapeTable;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parser for {@code books.toscrape.com} listing pages.
 */
public final class BooksScraper {
    public static final String DEFAULT_START_URL = "https://books.toscrape.com/";
    public static final String EXTRACTION_RULE = "article.product_pod (h3 a[title], p.price_color, p.star-rating, p.instock.availability)";

    private BooksScraper() {
    }

    /**
     * Parses book entries from a single HTML page.
     */
    public static List<ScrapedBook> parseBooks(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        Elements cards = doc.select("article.product_pod");
        List<ScrapedBook> books = new ArrayList<>(cards.size());

        for (Element card : cards) {
            Element link = card.selectFirst("h3 a");
            String title = "";
            String detailUrl = "";
            if (link != null) {
                title = link.hasAttr("title") ? link.attr("title").trim() : link.text().trim();
                detailUrl = link.absUrl("href");
            }

            Element priceEl = card.selectFirst("p.price_color");
            String priceText = priceEl == null ? "" : priceEl.text().trim();
            double priceVal = parsePrice(priceText);

            Element ratingEl = card.selectFirst("p.star-rating");
            int ratingVal = parseRating(ratingEl);
            String ratingText = ratingVal > 0 ? ratingVal + "/5" : "N/A";

            Element availEl = card.selectFirst("p.instock.availability");
            String availability = availEl == null ? "" : availEl.text().trim();

            if (!title.isEmpty()) {
                books.add(new ScrapedBook(title, priceText, priceVal, ratingText, ratingVal, availability, detailUrl));
            }
        }
        return books;
    }

    /**
     * Extracts the absolute URL of the next listing page, or {@code null} if on the last page.
     */
    public static String findNextPageUrl(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        Element next = doc.selectFirst("li.next a");
        if (next == null) {
            return null;
        }
        String abs = next.absUrl("href");
        return abs.isBlank() ? null : abs;
    }

    /**
     * Converts parsed books into a uniform {@link ScrapeTable}.
     */
    public static ScrapeTable toTable(List<ScrapedBook> books) {
        List<String> headers = List.of("Title", "Price", "Rating", "Availability", "URL");
        List<List<String>> rows = new ArrayList<>(books.size());
        for (ScrapedBook book : books) {
            rows.add(List.of(
                    book.title(),
                    book.price(),
                    book.ratingValue() > 0 ? Integer.toString(book.ratingValue()) : "N/A",
                    book.availability(),
                    book.detailUrl()
            ));
        }
        return new ScrapeTable(headers, rows);
    }

    private static double parsePrice(String priceText) {
        if (priceText == null || priceText.isBlank()) {
            return 0.0;
        }
        String digits = priceText.replaceAll("[^0-9.]", "");
        if (digits.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private static int parseRating(Element ratingElement) {
        if (ratingElement == null) {
            return 0;
        }
        for (String cls : ratingElement.classNames()) {
            int val = switch (cls.toLowerCase(Locale.ROOT)) {
                case "one" -> 1;
                case "two" -> 2;
                case "three" -> 3;
                case "four" -> 4;
                case "five" -> 5;
                default -> 0;
            };
            if (val > 0) {
                return val;
            }
        }
        return 0;
    }
}
