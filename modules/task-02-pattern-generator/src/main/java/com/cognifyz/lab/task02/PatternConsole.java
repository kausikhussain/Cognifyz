package com.cognifyz.lab.task02;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

/**
 * Interactive console interface for selecting and generating number patterns.
 */
public class PatternConsole {
    private final Scanner scanner;
    private final PrintStream out;
    private final ConsoleStyle style;

    public PatternConsole(Scanner scanner, PrintStream out, ConsoleStyle style) {
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.style = Objects.requireNonNull(style, "style must not be null");
    }

    /**
     * Runs the interactive menu loop until Exit is selected or EOF is reached.
     */
    public void run() {
        out.println(style.banner("COGNIFYZ NUMBER PATTERN GENERATOR", "Level 1 - Task 2 | Loop-Driven Patterns"));

        boolean running = true;
        while (running) {
            printMenu();
            String rawChoice = readLine("Select a pattern (0-8): ");
            if (rawChoice == null) {
                out.println();
                out.println(style.warn("End of input detected. Exiting cleanly."));
                break;
            }

            String trimmed = rawChoice.trim();
            if ("0".equals(trimmed)) {
                out.println(style.success("Exiting Number Pattern Generator. Goodbye!"));
                running = false;
                continue;
            }
            if ("8".equals(trimmed)) {
                style.setColorEnabled(!style.isColorEnabled());
                out.println(style.success("ANSI colors turned " + (style.isColorEnabled() ? "ON" : "OFF") + "."));
                continue;
            }

            Integer menuId = parseIntSafe(trimmed);
            PatternType selected = menuId == null ? null : PatternType.fromMenuId(menuId);
            if (selected == null) {
                out.println(style.error("Invalid selection. Enter a number between 0 and 8."));
                continue;
            }

            Integer rows = promptRows(selected);
            if (rows == null) {
                out.println();
                out.println(style.warn("End of input detected. Exiting cleanly."));
                break;
            }

            String pattern = PatternGenerator.generate(selected, rows);
            out.println();
            out.println(style.heading("--- " + selected.getDisplayName() + " (rows = " + rows + ") ---"));
            out.println(pattern);
            out.println();
        }
    }

    private void printMenu() {
        out.println();
        out.println(style.heading("--- PATTERN MENU ---"));
        for (PatternType type : PatternType.values()) {
            out.println("  " + type.getMenuId() + ". " + type.getDisplayName()
                    + " (rows " + type.getMinRows() + "-" + type.getMaxRows() + ")");
        }
        out.println("  8. Toggle ANSI Colors (currently: " + (style.isColorEnabled() ? "ON" : "OFF") + ")");
        out.println("  0. Exit");
    }

    private Integer promptRows(PatternType type) {
        while (true) {
            String raw = readLine("Enter number of rows (" + type.getMinRows() + "-" + type.getMaxRows() + "): ");
            if (raw == null) {
                return null;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                out.println(style.error("Row count cannot be blank."));
                continue;
            }
            Integer value = parseIntSafe(trimmed);
            if (value == null) {
                out.println(style.error("'" + trimmed + "' is not a valid whole number."));
                continue;
            }
            if (value < type.getMinRows() || value > type.getMaxRows()) {
                out.println(style.error("Row count must be between "
                        + type.getMinRows() + " and " + type.getMaxRows() + "."));
                continue;
            }
            return value;
        }
    }

    private Integer parseIntSafe(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            return null;
        }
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
