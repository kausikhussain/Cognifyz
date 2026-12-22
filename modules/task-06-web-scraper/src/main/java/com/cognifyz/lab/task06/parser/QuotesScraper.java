package com.cognifyz.lab.task06.parser;

import com.cognifyz.lab.task06.model.ScrapedQuote;
import com.cognifyz.lab.task06.model.ScrapeTable;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser for {@code quotes.toscrape.com} listing pages.
 */
public final class QuotesScraper {
    public static final String DEFAULT_START_URL = "https://quotes.toscrape.com/";
    public static final String EXTRACTION_RULE = "div.quote (span.text, small.author, div.tags a.tag)";

    private QuotesScraper() {
    }

    /**
     * Parses quote entries from a single HTML page.
     */
    public static List<ScrapedQuote> parseQuotes(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        Elements blocks = doc.select("div.quote");
        List<ScrapedQuote> quotes = new ArrayList<>(blocks.size());

        for (Element block : blocks) {
            Element textEl = block.selectFirst("span.text");
            Element authorEl = block.selectFirst("small.author");
            Elements tagEls = block.select("div.tags a.tag");

            String text = textEl == null ? "" : textEl.text().trim();
            String author = authorEl == null ? "" : authorEl.text().trim();
            List<String> tags = new ArrayList<>(tagEls.size());
            for (Element tag : tagEls) {
                String tagText = tag.text().trim();
                if (!tagText.isEmpty()) {
                    tags.add(tagText);
                }
            }

            if (!text.isEmpty() || !author.isEmpty()) {
                quotes.add(new ScrapedQuote(text, author, tags));
            }
        }
        return quotes;
    }

    /**
     * Extracts the absolute URL of the next quote page, or {@code null} if none exists.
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
     * Converts parsed quotes into a uniform {@link ScrapeTable}.
     */
    public static ScrapeTable toTable(List<ScrapedQuote> quotes) {
        List<String> headers = List.of("Quote", "Author", "Tags");
        List<List<String>> rows = new ArrayList<>(quotes.size());
        for (ScrapedQuote q : quotes) {
            rows.add(List.of(q.text(), q.author(), q.tagsJoined()));
        }
        return new ScrapeTable(headers, rows);
    }
}
