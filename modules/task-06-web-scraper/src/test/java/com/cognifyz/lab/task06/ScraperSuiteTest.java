package com.cognifyz.lab.task06;

import com.cognifyz.lab.task06.export.CsvExporter;
import com.cognifyz.lab.task06.export.ExportPathValidator;
import com.cognifyz.lab.task06.export.JsonExporter;
import com.cognifyz.lab.task06.http.HttpFetcher;
import com.cognifyz.lab.task06.http.HttpResponseData;
import com.cognifyz.lab.task06.http.RobotsTxtPolicy;
import com.cognifyz.lab.task06.http.SsrfGuard;
import com.cognifyz.lab.task06.http.UrlValidator;
import com.cognifyz.lab.task06.model.ScrapedBook;
import com.cognifyz.lab.task06.model.ScrapedQuote;
import com.cognifyz.lab.task06.model.ScrapeResult;
import com.cognifyz.lab.task06.model.ScrapeTable;
import com.cognifyz.lab.task06.parser.BooksScraper;
import com.cognifyz.lab.task06.parser.GenericPageScraper;
import com.cognifyz.lab.task06.parser.QuotesScraper;
import com.cognifyz.lab.task06.service.ScrapeException;
import com.cognifyz.lab.task06.service.WebScraperService;
import com.cognifyz.lab.task06.ui.ConsoleStyle;
import com.cognifyz.lab.task06.ui.ScraperConsole;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScraperSuiteTest {

    @TempDir
    Path tempDir;

    private static SsrfGuard publicGuard() {
        return new SsrfGuard(host -> new InetAddress[]{InetAddress.getByName("93.184.216.34")});
    }

    private static String fixture(String path) throws IOException {
        try (InputStream in = ScraperSuiteTest.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Fixture not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void urlValidatorChecksSchemeHostAndEmbeddedCredentials() {
        assertEquals("https://books.toscrape.com/",
                UrlValidator.validateHttpUrl("https://books.toscrape.com/").toString());
        assertThrows(ScrapeException.class, () -> UrlValidator.validateHttpUrl(""));
        assertThrows(ScrapeException.class, () -> UrlValidator.validateHttpUrl("ftp://example.org/"));
        assertThrows(ScrapeException.class, () -> UrlValidator.validateHttpUrl("https://user:pass@example.org/"));
        assertThrows(ScrapeException.class, () -> UrlValidator.validateHttpUrl("example.org"));
        assertEquals("https://example.org:8443/robots.txt",
                UrlValidator.robotsTxtUriFor(URI.create("https://example.org:8443/items")).toString());
    }

    @Test
    void robotsPolicyEnforcesSpecificGroupAndLongestPrefix() {
        String txt = """
                User-agent: *
                Disallow: /private/
                Allow: /private/public.html
                """;
        RobotsTxtPolicy policy = RobotsTxtPolicy.parse(txt, "CognifyzDeveloperLabScraper/1.0");
        assertFalse(policy.isAllowed("/private/data"));
        assertTrue(policy.isAllowed("/private/public.html"));
    }

    @Test
    void parsesBooksQuotesGenericAndMalformedHtml() throws IOException {
        String booksHtml = fixture("fixtures/books-page-1.html");
        List<ScrapedBook> books = BooksScraper.parseBooks(booksHtml, "https://books.toscrape.com/");
        assertEquals(2, books.size());
        assertEquals("A Light in the Attic", books.get(0).title());
        assertEquals("https://books.toscrape.com/catalogue/page-2.html",
                BooksScraper.findNextPageUrl(booksHtml, "https://books.toscrape.com/"));

        String quotesHtml = fixture("fixtures/quotes-page-1.html");
        List<ScrapedQuote> quotes = QuotesScraper.parseQuotes(quotesHtml, "https://quotes.toscrape.com/");
        assertEquals(2, quotes.size());
        assertEquals("change, thinking", quotes.get(0).tagsJoined());
        assertNull(QuotesScraper.findNextPageUrl(fixture("fixtures/quotes-page-2.html"), "https://quotes.toscrape.com/page/2/"));

        String generic = fixture("fixtures/generic-sample.html");
        assertEquals("Sample Documentation Page",
                GenericPageScraper.parseTitle(generic, "https://example.org/docs/").rows().get(0).get(0));
        assertTrue(GenericPageScraper.parseTitle("<html><body></body></html>", "https://example.org/").isEmpty());
        assertEquals(2, GenericPageScraper.parseHeadings(generic, "https://example.org/docs/").rowCount());
        assertEquals(2, GenericPageScraper.parseParagraphs(generic, "https://example.org/docs/").rowCount());
        assertEquals("https://example.org/guide/start",
                GenericPageScraper.parseLinks(generic, "https://example.org/docs/").rows().get(0).get(1));
        assertEquals(7, GenericPageScraper.parseOverview(generic, "https://example.org/docs/").rowCount());
        assertEquals("Getting Started",
                GenericPageScraper.parseByCssSelector(generic, "https://example.org/", "a.doc-link", "title")
                        .rows().get(0).get(2));
        assertTrue(GenericPageScraper.parseByCssSelector("<div><p>unclosed", "https://example.org/", ".missing", null).isEmpty());
        assertThrows(ScrapeException.class,
                () -> GenericPageScraper.parseByCssSelector("<p>x</p>", "https://example.org/", "div[broken", null));

        ScrapeTable booksTable = BooksScraper.toTable(books);
        assertEquals(1, booksTable.filterByKeyword("attic").rowCount());
        assertEquals(2, booksTable.filterByKeyword("   ").rowCount());
    }

    @Test
    void csvAndJacksonJsonExportsHandleSpecialCharsAndBlockPathTraversal() throws IOException {
        assertEquals("\"a, \"\"b\"\"\nc\"", CsvExporter.escapeCell("a, \"b\"\nc"));
        assertEquals("'=SUM(A1)", CsvExporter.escapeCell("=SUM(A1)"));
        assertEquals("'+1", CsvExporter.escapeCell("+1"));
        assertEquals("'-1", CsvExporter.escapeCell("-1"));
        assertEquals("'@cmd", CsvExporter.escapeCell("@cmd"));

        ScrapeTable table = new ScrapeTable(
                List.of("Quote", "Author", "Empty"),
                List.of(List.of("He said \"hi\"\nline2 & café", "A. Author", ""))
        );
        ScrapeResult result = new ScrapeResult("https://quotes.toscrape.com/", "Quotes", "div.quote", 1, table, List.of());

        Path csvFile = ExportPathValidator.resolveSafeExportPath(tempDir, "quotes", "default.csv", ".csv");
        CsvExporter.export(table, csvFile);
        assertTrue(Files.readString(csvFile, StandardCharsets.UTF_8).contains("\"He said \"\"hi\"\"\nline2 & café\""));

        Path jsonFile = ExportPathValidator.resolveSafeExportPath(tempDir, "quotes.json", "default.json", ".json");
        JsonExporter.export(result, jsonFile);
        JsonNode root = new ObjectMapper().readTree(Files.readString(jsonFile, StandardCharsets.UTF_8));
        assertEquals(1, root.get("rowCount").asInt());
        assertEquals("He said \"hi\"\nline2 & café", root.get("records").get(0).get("Quote").asText());

        assertThrows(ScrapeException.class,
                () -> ExportPathValidator.resolveSafeExportPath(tempDir, "../escape.csv", "default.csv", ".csv"));
        assertThrows(ScrapeException.class,
                () -> ExportPathValidator.resolveSafeExportPath(tempDir, "sub/file.csv", "default.csv", ".csv"));
    }

    @Test
    void servicePaginatesBlocksRobotsHttpErrorsNonHtmlAndSsrf() throws IOException {
        Map<String, HttpResponseData> map = new HashMap<>();
        map.put("https://books.toscrape.com/robots.txt",
                new HttpResponseData("https://books.toscrape.com/robots.txt", 404, "text/plain", ""));
        map.put("https://books.toscrape.com/",
                new HttpResponseData("https://books.toscrape.com/", 200, "text/html", fixture("fixtures/books-page-1.html")));
        map.put("https://books.toscrape.com/catalogue/page-2.html",
                new HttpResponseData("https://books.toscrape.com/catalogue/page-2.html", 200, "text/html",
                        fixture("fixtures/books-page-2.html")));
        map.put("https://quotes.toscrape.com/robots.txt",
                new HttpResponseData("https://quotes.toscrape.com/robots.txt", 404, "text/plain", ""));
        map.put("https://quotes.toscrape.com/",
                new HttpResponseData("https://quotes.toscrape.com/", 200, "text/html", fixture("fixtures/quotes-page-1.html")));
        map.put("https://quotes.toscrape.com/page/2/",
                new HttpResponseData("https://quotes.toscrape.com/page/2/", 200, "text/html",
                        fixture("fixtures/quotes-page-2.html")));

        HttpFetcher fake = uri -> map.getOrDefault(uri.toString(),
                new HttpResponseData(uri.toString(), 404, "text/plain", ""));
        WebScraperService service = new WebScraperService(fake, publicGuard(), "CognifyzDeveloperLabScraper/1.0", 0L);

        ScrapeResult books = service.scrapeBooks("https://books.toscrape.com/", 2);
        assertEquals(3, books.table().rowCount());
        assertEquals("£12.50", books.table().sortByColumn(1, true).rows().get(0).get(1));
        assertEquals(3, service.scrapeQuotes("https://quotes.toscrape.com/", 2).table().rowCount());
        assertEquals(2, service.getHistory().size());

        // Block localhost via SSRF before any HTTP fetch occurs.
        assertThrows(ScrapeException.class,
                () -> service.scrapeGeneric("http://localhost:8080/secret", WebScraperService.GenericMode.TITLE));

        // Block robots disallow, HTTP 503, and non-HTML.
        HttpFetcher blockedRobots = uri -> uri.getPath().endsWith("/robots.txt")
                ? new HttpResponseData(uri.toString(), 200, "text/plain", "User-agent: *\nDisallow: /secret/")
                : new HttpResponseData(uri.toString(), 200, "text/html", "<title>No</title>");
        assertThrows(ScrapeException.class,
                () -> new WebScraperService(blockedRobots, publicGuard(), "Bot", 0L)
                        .scrapeGeneric("https://example.org/secret/page", WebScraperService.GenericMode.TITLE));

        HttpFetcher err503 = uri -> uri.getPath().endsWith("/robots.txt")
                ? new HttpResponseData(uri.toString(), 404, "text/plain", "")
                : new HttpResponseData(uri.toString(), 503, "text/html", "");
        assertThrows(ScrapeException.class,
                () -> new WebScraperService(err503, publicGuard(), "Bot", 0L)
                        .scrapeGeneric("https://example.org/", WebScraperService.GenericMode.TITLE));

        HttpFetcher pdf = uri -> uri.getPath().endsWith("/robots.txt")
                ? new HttpResponseData(uri.toString(), 404, "text/plain", "")
                : new HttpResponseData(uri.toString(), 200, "application/pdf", "%PDF");
        assertThrows(ScrapeException.class,
                () -> new WebScraperService(pdf, publicGuard(), "Bot", 0L)
                        .scrapeGeneric("https://example.org/a.pdf", WebScraperService.GenericMode.TITLE));
    }

    @Test
    void consoleValidatesUrlImmediatelyHandlesExportsAndEof() throws IOException {
        String html = fixture("fixtures/books-page-1.html");
        HttpFetcher fake = uri -> uri.getPath().endsWith("/robots.txt")
                ? new HttpResponseData(uri.toString(), 404, "text/plain", "")
                : new HttpResponseData(uri.toString(), 200, "text/html", html);
        WebScraperService service = new WebScraperService(fake, publicGuard(), "Bot", 0L);

        String script = String.join("\n",
                "3", "not-a-url",       // rejected immediately without asking permission/mode!
                "1", "1",
                "8", "../evil.csv",     // blocked traversal
                "8", "books.csv",
                "9", "books.json",
                "10",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner s = new Scanner(script);
             PrintStream p = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new ScraperConsole(s, p, service, tempDir, new ConsoleStyle(false)).run();
        }
        String text = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("must include http:// or https://"));
        assertTrue(text.contains("Invalid export filename"));
        assertTrue(Files.exists(tempDir.resolve("books.csv")));
        assertTrue(Files.exists(tempDir.resolve("books.json")));
    }
}
