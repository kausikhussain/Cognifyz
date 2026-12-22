package com.cognifyz.lab.task06.parser;

import com.cognifyz.lab.task06.model.ScrapeTable;
import com.cognifyz.lab.task06.service.ScrapeException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.jsoup.select.Selector;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic HTML extractor supporting title, headings, paragraphs, links, and custom CSS selectors.
 */
public final class GenericPageScraper {
    private GenericPageScraper() {
    }

    /**
     * Extracts the page title, headings (h1-h6), paragraphs, and links into a unified table.
     */
    public static ScrapeTable parseOverview(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        List<List<String>> rows = new ArrayList<>();

        String title = doc.title() == null ? "" : doc.title().trim();
        rows.add(List.of("Title", "title", title.isEmpty() ? "(No title found)" : title, ""));

        for (Element heading : doc.select("h1, h2, h3, h4, h5, h6")) {
            String text = heading.text().trim();
            if (!text.isEmpty()) {
                rows.add(List.of("Heading", heading.tagName(), text, ""));
            }
        }

        for (Element paragraph : doc.select("p")) {
            String text = paragraph.text().trim();
            if (!text.isEmpty()) {
                rows.add(List.of("Paragraph", "p", text, ""));
            }
        }

        for (Element link : doc.select("a[href]")) {
            String text = link.text().trim();
            String href = link.absUrl("href");
            if (href.isEmpty()) {
                href = link.attr("href").trim();
            }
            if (!href.isEmpty()) {
                rows.add(List.of("Link", "a", text.isEmpty() ? "(no text)" : text, href));
            }
        }

        return new ScrapeTable(List.of("Type", "Tag", "Content", "Target"), rows);
    }

    /**
     * Extracts only the page title.
     */
    public static ScrapeTable parseTitle(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        String title = doc.title() == null ? "" : doc.title().trim();
        if (title.isEmpty()) {
            return new ScrapeTable(List.of("Title"), List.of());
        }
        return new ScrapeTable(List.of("Title"), List.of(List.of(title)));
    }

    /**
     * Extracts headings ({@code h1} through {@code h6}).
     */
    public static ScrapeTable parseHeadings(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        List<List<String>> rows = new ArrayList<>();
        for (Element h : doc.select("h1, h2, h3, h4, h5, h6")) {
            String text = h.text().trim();
            if (!text.isEmpty()) {
                rows.add(List.of(h.tagName(), text));
            }
        }
        return new ScrapeTable(List.of("Level", "Heading"), rows);
    }

    /**
     * Extracts non-empty paragraphs.
     */
    public static ScrapeTable parseParagraphs(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        List<List<String>> rows = new ArrayList<>();
        int index = 1;
        for (Element p : doc.select("p")) {
            String text = p.text().trim();
            if (!text.isEmpty()) {
                rows.add(List.of(Integer.toString(index++), text));
            }
        }
        return new ScrapeTable(List.of("#", "Paragraph"), rows);
    }

    /**
     * Extracts anchor links with resolved absolute URLs where available.
     */
    public static ScrapeTable parseLinks(String html, String baseUrl) {
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        List<List<String>> rows = new ArrayList<>();
        for (Element a : doc.select("a[href]")) {
            String href = a.absUrl("href");
            if (href.isEmpty()) {
                href = a.attr("href").trim();
            }
            if (!href.isEmpty()) {
                rows.add(List.of(a.text().trim().isEmpty() ? "(no text)" : a.text().trim(), href));
            }
        }
        return new ScrapeTable(List.of("Text", "URL"), rows);
    }

    /**
     * Extracts matching elements for a user-supplied CSS selector and optional attribute name.
     * Passing {@code null} or blank for {@code attribute} extracts the element's text content.
     */
    public static ScrapeTable parseByCssSelector(String html, String baseUrl, String cssSelector, String attribute) {
        if (cssSelector == null || cssSelector.isBlank()) {
            throw new ScrapeException("CSS selector cannot be blank.");
        }
        Document doc = Jsoup.parse(html == null ? "" : html, baseUrl == null ? "" : baseUrl);
        Elements matched;
        try {
            matched = doc.select(cssSelector.trim());
        } catch (Selector.SelectorParseException ex) {
            throw new ScrapeException("Invalid CSS selector '" + cssSelector.trim() + "': " + ex.getMessage(), ex);
        }

        boolean readAttr = attribute != null && !attribute.isBlank();
        String attrName = readAttr ? attribute.trim() : "";
        String valueHeader = readAttr ? "Attribute (" + attrName + ")" : "Text";

        List<List<String>> rows = new ArrayList<>(matched.size());
        int idx = 1;
        for (Element el : matched) {
            String value;
            if (readAttr) {
                value = ("href".equalsIgnoreCase(attrName) || "src".equalsIgnoreCase(attrName))
                        ? firstNonEmpty(el.absUrl(attrName), el.attr(attrName))
                        : el.attr(attrName);
            } else {
                value = el.text().trim();
            }
            rows.add(List.of(Integer.toString(idx++), el.tagName(), value));
        }
        return new ScrapeTable(List.of("#", "Tag", valueHeader), rows);
    }

    private static String firstNonEmpty(String primary, String fallback) {
        if (primary != null && !primary.isEmpty()) {
            return primary;
        }
        return fallback == null ? "" : fallback;
    }
}
