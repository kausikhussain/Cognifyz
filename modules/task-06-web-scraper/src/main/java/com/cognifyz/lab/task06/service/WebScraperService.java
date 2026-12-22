package com.cognifyz.lab.task06.service;

import com.cognifyz.lab.task06.http.HttpFetcher;
import com.cognifyz.lab.task06.http.HttpResponseData;
import com.cognifyz.lab.task06.http.JsoupHttpFetcher;
import com.cognifyz.lab.task06.http.RobotsTxtChecker;
import com.cognifyz.lab.task06.http.SafeHttpClient;
import com.cognifyz.lab.task06.http.SsrfGuard;
import com.cognifyz.lab.task06.http.UrlValidator;
import com.cognifyz.lab.task06.model.ScrapeHistoryEntry;
import com.cognifyz.lab.task06.model.ScrapeResult;
import com.cognifyz.lab.task06.model.ScrapeTable;
import com.cognifyz.lab.task06.model.ScrapedBook;
import com.cognifyz.lab.task06.model.ScrapedQuote;
import com.cognifyz.lab.task06.parser.BooksScraper;
import com.cognifyz.lab.task06.parser.GenericPageScraper;
import com.cognifyz.lab.task06.parser.QuotesScraper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Orchestrates URL validation, SSRF guarding, {@code robots.txt} checks, safe redirect following,
 * polite rate limiting, HTML parsing, and session history tracking.
 */
public class WebScraperService {
    public static final int DEFAULT_POLITE_DELAY_MS = 1000;
    public static final int MAX_PAGE_LIMIT = 10;

    private final SsrfGuard ssrfGuard;
    private final SafeHttpClient httpClient;
    private final RobotsTxtChecker robotsChecker;
    private final long delayMs;
    private final List<ScrapeHistoryEntry> history = new ArrayList<>();

    public WebScraperService() {
        this(new JsoupHttpFetcher(), new SsrfGuard(), JsoupHttpFetcher.USER_AGENT, DEFAULT_POLITE_DELAY_MS);
    }

    public WebScraperService(HttpFetcher fetcher, SsrfGuard ssrfGuard, String userAgentToken, long delayMs) {
        this(fetcher, ssrfGuard, userAgentToken, delayMs,
                SafeHttpClient.DEFAULT_MAX_REDIRECTS, SafeHttpClient.DEFAULT_MAX_BODY_BYTES);
    }

    public WebScraperService(
            HttpFetcher fetcher,
            SsrfGuard ssrfGuard,
            String userAgentToken,
            long delayMs,
            int maxRedirects,
            int maxBodyBytes
    ) {
        this.ssrfGuard = Objects.requireNonNull(ssrfGuard, "ssrfGuard must not be null");
        this.httpClient = new SafeHttpClient(fetcher, ssrfGuard, maxRedirects, maxBodyBytes);
        this.robotsChecker = new RobotsTxtChecker(httpClient, userAgentToken);
        this.delayMs = Math.max(0L, delayMs);
    }

    public ScrapeResult scrapeBooks(String startUrl, int maxPages) {
        int pageLimit = validatePageLimit(maxPages);
        List<ScrapedBook> allBooks = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        String currentUrl = (startUrl == null || startUrl.isBlank()) ? BooksScraper.DEFAULT_START_URL : startUrl;
        String initialUrl = UrlValidator.validateHttpUrl(currentUrl).toString();
        int pagesFetched = 0;

        while (currentUrl != null && pagesFetched < pageLimit) {
            URI uri = UrlValidator.validateHttpUrl(currentUrl);
            if (!visited.add(uri.toString())) {
                warnings.add("Stopped pagination to avoid revisiting " + uri);
                break;
            }
            if (pagesFetched > 0) {
                pausePolitely();
            }
            HttpResponseData response = fetchHtmlPage(uri, warnings);
            List<ScrapedBook> pageBooks = BooksScraper.parseBooks(response.body(), response.finalUrl());
            allBooks.addAll(pageBooks);
            pagesFetched++;

            if (pageBooks.isEmpty()) {
                warnings.add("No books matched on page " + pagesFetched + " (" + response.finalUrl() + ").");
            }
            currentUrl = BooksScraper.findNextPageUrl(response.body(), response.finalUrl());
        }

        ScrapeResult result = new ScrapeResult(
                initialUrl,
                "Books preset (books.toscrape.com)",
                BooksScraper.EXTRACTION_RULE,
                pagesFetched,
                BooksScraper.toTable(allBooks),
                warnings
        );
        recordHistory(result);
        return result;
    }

    public ScrapeResult scrapeQuotes(String startUrl, int maxPages) {
        int pageLimit = validatePageLimit(maxPages);
        List<ScrapedQuote> allQuotes = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        String currentUrl = (startUrl == null || startUrl.isBlank()) ? QuotesScraper.DEFAULT_START_URL : startUrl;
        String initialUrl = UrlValidator.validateHttpUrl(currentUrl).toString();
        int pagesFetched = 0;

        while (currentUrl != null && pagesFetched < pageLimit) {
            URI uri = UrlValidator.validateHttpUrl(currentUrl);
            if (!visited.add(uri.toString())) {
                warnings.add("Stopped pagination to avoid revisiting " + uri);
                break;
            }
            if (pagesFetched > 0) {
                pausePolitely();
            }
            HttpResponseData response = fetchHtmlPage(uri, warnings);
            List<ScrapedQuote> pageQuotes = QuotesScraper.parseQuotes(response.body(), response.finalUrl());
            allQuotes.addAll(pageQuotes);
            pagesFetched++;

            if (pageQuotes.isEmpty()) {
                warnings.add("No quotes matched on page " + pagesFetched + " (" + response.finalUrl() + ").");
            }
            currentUrl = QuotesScraper.findNextPageUrl(response.body(), response.finalUrl());
        }

        ScrapeResult result = new ScrapeResult(
                initialUrl,
                "Quotes preset (quotes.toscrape.com)",
                QuotesScraper.EXTRACTION_RULE,
                pagesFetched,
                QuotesScraper.toTable(allQuotes),
                warnings
        );
        recordHistory(result);
        return result;
    }

    public ScrapeResult scrapeGeneric(String url, GenericMode mode) {
        Objects.requireNonNull(mode, "mode must not be null");
        URI uri = UrlValidator.validateHttpUrl(url);
        List<String> warnings = new ArrayList<>();
        HttpResponseData response = fetchHtmlPage(uri, warnings);

        ScrapeTable table = switch (mode) {
            case OVERVIEW -> GenericPageScraper.parseOverview(response.body(), response.finalUrl());
            case TITLE -> GenericPageScraper.parseTitle(response.body(), response.finalUrl());
            case HEADINGS -> GenericPageScraper.parseHeadings(response.body(), response.finalUrl());
            case PARAGRAPHS -> GenericPageScraper.parseParagraphs(response.body(), response.finalUrl());
            case LINKS -> GenericPageScraper.parseLinks(response.body(), response.finalUrl());
        };
        if (table.isEmpty()) {
            warnings.add("No matching elements found for mode '" + mode.getLabel() + "'.");
        }

        ScrapeResult result = new ScrapeResult(
                response.finalUrl(),
                "Generic URL - " + mode.getLabel(),
                mode.getRule(),
                1,
                table,
                warnings
        );
        recordHistory(result);
        return result;
    }

    public ScrapeResult scrapeWithSelector(String url, String cssSelector, String attribute) {
        URI uri = UrlValidator.validateHttpUrl(url);
        List<String> warnings = new ArrayList<>();
        HttpResponseData response = fetchHtmlPage(uri, warnings);

        ScrapeTable table = GenericPageScraper.parseByCssSelector(
                response.body(), response.finalUrl(), cssSelector, attribute);
        if (table.isEmpty()) {
            warnings.add("No elements matched selector '" + cssSelector.trim() + "'.");
        }

        String rule = (attribute == null || attribute.isBlank())
                ? "CSS: " + cssSelector.trim() + " (text)"
                : "CSS: " + cssSelector.trim() + " [" + attribute.trim() + "]";
        ScrapeResult result = new ScrapeResult(
                response.finalUrl(),
                "Custom CSS Selector",
                rule,
                1,
                table,
                warnings
        );
        recordHistory(result);
        return result;
    }

    public List<ScrapeHistoryEntry> getHistory() {
        return List.copyOf(history);
    }

    public enum GenericMode {
        OVERVIEW("Overview (title, headings, paragraphs, links)", "title, h1-h6, p, a[href]"),
        TITLE("Page title", "title"),
        HEADINGS("Headings (h1-h6)", "h1, h2, h3, h4, h5, h6"),
        PARAGRAPHS("Paragraphs (p)", "p"),
        LINKS("Links (a[href])", "a[href]");

        private final String label;
        private final String rule;

        GenericMode(String label, String rule) {
            this.label = label;
            this.rule = rule;
        }

        public String getLabel() {
            return label;
        }

        public String getRule() {
            return rule;
        }
    }

    private HttpResponseData fetchHtmlPage(URI uri, List<String> warnings) {
        // Check SSRF BEFORE probing /robots.txt so internal addresses are never contacted.
        ssrfGuard.validateTarget(uri);

        RobotsTxtChecker.CheckResult robots = robotsChecker.check(uri);
        if (robots.note() != null) {
            warnings.add(robots.note());
        }
        if (!robots.allowed()) {
            throw new ScrapeException("Blocked by robots.txt policy for path: " + uri.getRawPath());
        }

        HttpResponseData response = httpClient.fetchSafely(uri);
        if (!response.isSuccess()) {
            throw new ScrapeException("HTTP error " + response.statusCode() + " while fetching: " + uri);
        }
        if (!response.isHtml()) {
            String ct = response.contentType() == null ? "(missing)" : response.contentType();
            throw new ScrapeException("Unsupported non-HTML Content-Type '" + ct + "' from: " + uri);
        }
        return response;
    }

    private int validatePageLimit(int maxPages) {
        if (maxPages < 1 || maxPages > MAX_PAGE_LIMIT) {
            throw new ScrapeException("Page limit must be between 1 and " + MAX_PAGE_LIMIT + ".");
        }
        return maxPages;
    }

    private void recordHistory(ScrapeResult result) {
        history.add(new ScrapeHistoryEntry(
                LocalDateTime.now(),
                result.sourceUrl(),
                result.modeLabel(),
                result.extractionRule(),
                result.pagesFetched(),
                result.table().rowCount()
        ));
    }

    private void pausePolitely() {
        if (delayMs <= 0L) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ScrapeException("Scraping interrupted while waiting between requests.", ex);
        }
    }
}
