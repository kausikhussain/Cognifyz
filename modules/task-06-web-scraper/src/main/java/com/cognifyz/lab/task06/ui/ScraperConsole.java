package com.cognifyz.lab.task06.ui;

import com.cognifyz.lab.task06.export.CsvExporter;
import com.cognifyz.lab.task06.export.ExportPathValidator;
import com.cognifyz.lab.task06.export.JsonExporter;
import com.cognifyz.lab.task06.http.UrlValidator;
import com.cognifyz.lab.task06.model.ScrapeHistoryEntry;
import com.cognifyz.lab.task06.model.ScrapeResult;
import com.cognifyz.lab.task06.model.ScrapeTable;
import com.cognifyz.lab.task06.parser.BooksScraper;
import com.cognifyz.lab.task06.parser.QuotesScraper;
import com.cognifyz.lab.task06.service.ScrapeException;
import com.cognifyz.lab.task06.service.WebScraperService;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * Interactive console interface for the Jsoup web scraper.
 */
public class ScraperConsole {
    private static final DateTimeFormatter HISTORY_TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Scanner scanner;
    private final PrintStream out;
    private final WebScraperService service;
    private final Path outputDir;
    private final ConsoleStyle style;

    private ScrapeResult lastResult;
    private ScrapeTable currentView;

    public ScraperConsole(Scanner scanner, PrintStream out, WebScraperService service,
                          Path outputDir, ConsoleStyle style) {
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.outputDir = Objects.requireNonNull(outputDir, "outputDir must not be null");
        this.style = Objects.requireNonNull(style, "style must not be null");
    }

    /**
     * Runs the interactive scraper menu loop until Exit is selected or EOF is reached.
     */
    public void run() {
        out.println(style.banner("COGNIFYZ INTERACTIVE WEB SCRAPER", "Level 3 - Task 6 | Responsible Jsoup Scraping"));
        out.println("Output directory: " + outputDir.toAbsolutePath().normalize());
        out.println("Policy: Public pages only, checks robots.txt, polite delay, no auth/CAPTCHA bypass.");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Select an option (0-11): ");
            if (choice == null) {
                out.println();
                out.println(style.warn("End of input detected. Exiting cleanly."));
                break;
            }

            switch (choice.trim()) {
                case "1" -> handleScrapeBooks();
                case "2" -> handleScrapeQuotes();
                case "3" -> handleGenericScrape();
                case "4" -> handleCustomSelector();
                case "5" -> handleViewLastResults();
                case "6" -> handleSearchResults();
                case "7" -> handleSortResults();
                case "8" -> handleExportCsv();
                case "9" -> handleExportJson();
                case "10" -> handleViewHistory();
                case "11" -> toggleColors();
                case "0" -> {
                    running = false;
                    out.println(style.success("Exiting Interactive Web Scraper. Goodbye!"));
                }
                default -> out.println(style.error("Invalid choice. Enter a number from 0 to 11."));
            }
        }
    }

    private void printMenu() {
        String activeSummary = (currentView == null)
                ? "none"
                : currentView.rowCount() + " row(s)";
        out.println();
        out.println(style.heading("--- SCRAPER MENU (active dataset: " + activeSummary + ") ---"));
        out.println("  1. Scrape Books preset (https://books.toscrape.com/)");
        out.println("  2. Scrape Quotes preset (https://quotes.toscrape.com/)");
        out.println("  3. Scrape custom public URL (title / headings / paragraphs / links / overview)");
        out.println("  4. Scrape custom public URL with CSS selector");
        out.println("  5. View current results table");
        out.println("  6. Search current results by keyword");
        out.println("  7. Sort current results by column");
        out.println("  8. Export current results to CSV");
        out.println("  9. Export current results to JSON");
        out.println(" 10. View scraping session history (" + service.getHistory().size() + ")");
        out.println(" 11. Toggle ANSI Colors (currently: " + (style.isColorEnabled() ? "ON" : "OFF") + ")");
        out.println("  0. Exit");
    }

    private void handleScrapeBooks() {
        Integer pages = promptPageLimit("Pages to fetch from books.toscrape.com (1-" + WebScraperService.MAX_PAGE_LIMIT + "): ");
        if (pages == null) {
            return;
        }
        try {
            out.println("Fetching " + pages + " page(s) politely from " + BooksScraper.DEFAULT_START_URL + " ...");
            setActiveResult(service.scrapeBooks(BooksScraper.DEFAULT_START_URL, pages));
            displayActiveResult();
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
        }
    }

    private void handleScrapeQuotes() {
        Integer pages = promptPageLimit("Pages to fetch from quotes.toscrape.com (1-" + WebScraperService.MAX_PAGE_LIMIT + "): ");
        if (pages == null) {
            return;
        }
        try {
            out.println("Fetching " + pages + " page(s) politely from " + QuotesScraper.DEFAULT_START_URL + " ...");
            setActiveResult(service.scrapeQuotes(QuotesScraper.DEFAULT_START_URL, pages));
            displayActiveResult();
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
        }
    }

    private void handleGenericScrape() {
        String url = promptCustomUrlWithPermission();
        if (url == null) {
            return;
        }
        out.println("Select extraction mode:");
        WebScraperService.GenericMode[] modes = WebScraperService.GenericMode.values();
        for (int i = 0; i < modes.length; i++) {
            out.println("  " + (i + 1) + ". " + modes[i].getLabel());
        }
        String modeRaw = readLine("Mode (1-" + modes.length + ") [default: 1]: ");
        if (modeRaw == null) {
            return;
        }
        WebScraperService.GenericMode selected = WebScraperService.GenericMode.OVERVIEW;
        if (!modeRaw.isBlank()) {
            try {
                int idx = Integer.parseInt(modeRaw.trim());
                if (idx < 1 || idx > modes.length) {
                    out.println(style.error("Invalid mode selection."));
                    return;
                }
                selected = modes[idx - 1];
            } catch (NumberFormatException ex) {
                out.println(style.error("Invalid mode number."));
                return;
            }
        }
        try {
            setActiveResult(service.scrapeGeneric(url, selected));
            displayActiveResult();
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
        }
    }

    private void handleCustomSelector() {
        String url = promptCustomUrlWithPermission();
        if (url == null) {
            return;
        }
        String selector = readLine("CSS selector (e.g., h2, div.quote span.text, a[href]): ");
        if (selector == null) {
            return;
        }
        if (selector.isBlank()) {
            out.println(style.error("CSS selector cannot be blank."));
            return;
        }
        String attribute = readLine("Optional HTML attribute (Enter for element text, e.g., href or title): ");
        if (attribute == null) {
            return;
        }
        try {
            setActiveResult(service.scrapeWithSelector(url, selector, attribute));
            displayActiveResult();
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
        }
    }

    private void handleViewLastResults() {
        if (!ensureHasActiveResults()) {
            return;
        }
        displayActiveResult();
    }

    private void handleSearchResults() {
        if (!ensureHasActiveResults()) {
            return;
        }
        String keyword = readLine("Keyword to filter current results (blank resets filter): ");
        if (keyword == null) {
            return;
        }
        if (keyword.isBlank()) {
            currentView = lastResult.table();
            out.println(style.success("Filter cleared. Showing all " + currentView.rowCount() + " row(s)."));
        } else {
            currentView = lastResult.table().filterByKeyword(keyword);
            out.println(style.success("Matched " + currentView.rowCount() + " row(s) for '" + keyword.trim() + "'."));
        }
        out.println(TableFormatter.format(currentView));
    }

    private void handleSortResults() {
        if (!ensureHasActiveResults()) {
            return;
        }
        List<String> headers = currentView.headers();
        out.println("Columns:");
        for (int i = 0; i < headers.size(); i++) {
            out.println("  " + (i + 1) + ". " + headers.get(i));
        }
        String colRaw = readLine("Sort by column (1-" + headers.size() + "): ");
        if (colRaw == null) {
            return;
        }
        int colIdx;
        try {
            colIdx = Integer.parseInt(colRaw.trim()) - 1;
            if (colIdx < 0 || colIdx >= headers.size()) {
                out.println(style.error("Column number out of range."));
                return;
            }
        } catch (NumberFormatException ex) {
            out.println(style.error("Invalid column number."));
            return;
        }
        String dirRaw = readLine("Direction (a=ascending, d=descending) [default: a]: ");
        if (dirRaw == null) {
            return;
        }
        boolean ascending = !dirRaw.trim().equalsIgnoreCase("d") && !dirRaw.trim().equalsIgnoreCase("desc");
        currentView = currentView.sortByColumn(colIdx, ascending);
        out.println(style.success("Sorted by '" + headers.get(colIdx) + "' (" + (ascending ? "ASC" : "DESC") + ")."));
        out.println(TableFormatter.format(currentView));
    }

    private void handleExportCsv() {
        if (!ensureHasActiveResults()) {
            return;
        }
        String name = readLine("CSV filename (saved in output dir, default 'scrape-results.csv'): ");
        if (name == null) {
            return;
        }
        Path target;
        try {
            target = ExportPathValidator.resolveSafeExportPath(outputDir, name, "scrape-results.csv", ".csv");
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
            return;
        }
        try {
            Path saved = CsvExporter.export(currentView, target);
            out.println(style.success("Exported " + currentView.rowCount() + " row(s) to CSV: " + saved));
        } catch (IOException ex) {
            out.println(style.error("CSV export failed: " + ex.getMessage()));
        }
    }

    private void handleExportJson() {
        if (!ensureHasActiveResults()) {
            return;
        }
        String name = readLine("JSON filename (saved in output dir, default 'scrape-results.json'): ");
        if (name == null) {
            return;
        }
        Path target;
        try {
            target = ExportPathValidator.resolveSafeExportPath(outputDir, name, "scrape-results.json", ".json");
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
            return;
        }
        ScrapeResult exportPayload = new ScrapeResult(
                lastResult.sourceUrl(),
                lastResult.modeLabel(),
                lastResult.extractionRule(),
                lastResult.pagesFetched(),
                currentView,
                lastResult.warnings()
        );
        try {
            Path saved = JsonExporter.export(exportPayload, target);
            out.println(style.success("Exported " + currentView.rowCount() + " row(s) to JSON: " + saved));
        } catch (IOException ex) {
            out.println(style.error("JSON export failed: " + ex.getMessage()));
        }
    }

    private void handleViewHistory() {
        List<ScrapeHistoryEntry> entries = service.getHistory();
        out.println();
        out.println(style.heading("--- SCRAPING SESSION HISTORY ---"));
        if (entries.isEmpty()) {
            out.println("  (No scraping operations performed yet.)");
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            ScrapeHistoryEntry e = entries.get(i);
            out.printf(Locale.ROOT, "  %2d. [%s] %s | %s | pages=%d | rows=%d%n",
                    i + 1, e.timestamp().format(HISTORY_TIME), e.modeLabel(),
                    e.sourceUrl(), e.pagesFetched(), e.rowsExtracted());
        }
    }

    private String promptCustomUrlWithPermission() {
        String url = readLine("Enter public http/https URL: ");
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        try {
            UrlValidator.validateHttpUrl(trimmed);
        } catch (ScrapeException ex) {
            out.println(style.error(ex.getMessage()));
            return null;
        }
        String confirm = readLine("Confirm you have permission to scrape this public page? (y/n): ");
        if (confirm == null) {
            return null;
        }
        String normalized = confirm.trim().toLowerCase(Locale.ROOT);
        if (!"y".equals(normalized) && !"yes".equals(normalized)) {
            out.println(style.warn("Scraping cancelled."));
            return null;
        }
        return trimmed;
    }

    private Integer promptPageLimit(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            if (raw.isBlank()) {
                return 1;
            }
            try {
                int pages = Integer.parseInt(raw.trim());
                if (pages >= 1 && pages <= WebScraperService.MAX_PAGE_LIMIT) {
                    return pages;
                }
                out.println(style.error("Please enter a number from 1 to " + WebScraperService.MAX_PAGE_LIMIT + "."));
            } catch (NumberFormatException ex) {
                out.println(style.error("'" + raw.trim() + "' is not a valid whole number."));
            }
        }
    }

    private void setActiveResult(ScrapeResult result) {
        this.lastResult = result;
        this.currentView = result.table();
    }

    private void displayActiveResult() {
        out.println();
        out.println(style.heading("--- SCRAPE RESULTS ---"));
        out.println("Source URL:      " + lastResult.sourceUrl());
        out.println("Mode:            " + lastResult.modeLabel());
        out.println("Extraction Rule: " + lastResult.extractionRule());
        out.println("Pages Fetched:   " + lastResult.pagesFetched());
        out.println("Rows Displayed:  " + currentView.rowCount() + " (total fetched: " + lastResult.table().rowCount() + ")");
        for (String warning : lastResult.warnings()) {
            out.println(style.warn(warning));
        }
        out.println(TableFormatter.format(currentView));
    }

    private boolean ensureHasActiveResults() {
        if (lastResult == null || currentView == null) {
            out.println(style.warn("No scraped results available yet. Run option 1-4 first."));
            return false;
        }
        return true;
    }

    private void toggleColors() {
        style.setColorEnabled(!style.isColorEnabled());
        out.println(style.success("ANSI colors turned " + (style.isColorEnabled() ? "ON" : "OFF") + "."));
    }

    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }
}
