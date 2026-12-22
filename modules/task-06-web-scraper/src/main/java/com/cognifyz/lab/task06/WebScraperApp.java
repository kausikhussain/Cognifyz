package com.cognifyz.lab.task06;

import com.cognifyz.lab.task06.http.JsoupHttpFetcher;
import com.cognifyz.lab.task06.http.SsrfGuard;
import com.cognifyz.lab.task06.service.WebScraperService;
import com.cognifyz.lab.task06.ui.ConsoleStyle;
import com.cognifyz.lab.task06.ui.ScraperConsole;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Entry point for Level 3, Task 06: Interactive Web Scraper.
 * Supports {@code --no-color}, {@code --color}, {@code --output-dir <path>}, and {@code --delay-ms <ms>}.
 */
public final class WebScraperApp {
    public static final String DEFAULT_OUTPUT_DIR = "output";

    private WebScraperApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            launch(scanner, System.out, args);
        }
    }

    /**
     * Launches Task 06 using caller-owned streams (allows reuse by the unified launcher).
     */
    public static void launch(Scanner scanner, PrintStream out, String[] args) {
        ConsoleStyle style = new ConsoleStyle(ConsoleStyle.detectDefaultColorSupport(args));
        Path outputDir = resolveOutputDir(args);
        long delayMs = resolveDelayMs(args);

        WebScraperService service = new WebScraperService(
                new JsoupHttpFetcher(), new SsrfGuard(), JsoupHttpFetcher.USER_AGENT, delayMs);

        new ScraperConsole(scanner, out, service, outputDir, style).run();
    }

    static Path resolveOutputDir(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if ("--output-dir".equalsIgnoreCase(args[i]) && i + 1 < args.length) {
                return Path.of(args[i + 1]);
            }
            if (args[i].startsWith("--output-dir=")) {
                return Path.of(args[i].substring("--output-dir=".length()));
            }
        }
        return Path.of(DEFAULT_OUTPUT_DIR);
    }

    static long resolveDelayMs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            String raw = null;
            if ("--delay-ms".equalsIgnoreCase(args[i]) && i + 1 < args.length) {
                raw = args[i + 1];
            } else if (args[i].startsWith("--delay-ms=")) {
                raw = args[i].substring("--delay-ms=".length());
            }
            if (raw != null) {
                try {
                    return Math.max(0L, Long.parseLong(raw.trim()));
                } catch (NumberFormatException ignored) {
                    return WebScraperService.DEFAULT_POLITE_DELAY_MS;
                }
            }
        }
        return WebScraperService.DEFAULT_POLITE_DELAY_MS;
    }
}
