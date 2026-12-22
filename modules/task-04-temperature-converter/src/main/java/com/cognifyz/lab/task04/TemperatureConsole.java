package com.cognifyz.lab.task04;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * Interactive console UI for converting between Celsius and Fahrenheit using {@link BigDecimal}.
 */
public class TemperatureConsole {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final BigDecimal MAX_MAGNITUDE = new BigDecimal("1000000000000");

    private final Scanner scanner;
    private final PrintStream out;
    private final ConsoleStyle style;
    private final List<ConversionRecord> history = new ArrayList<>();

    public TemperatureConsole(Scanner scanner, PrintStream out, ConsoleStyle style) {
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.style = Objects.requireNonNull(style, "style must not be null");
    }

    public void run() {
        out.println(style.banner("COGNIFYZ TEMPERATURE CONVERTER", "Level 2 - Task 04 | BigDecimal Precision"));
        out.println("Precision policy: DECIMAL64 internal math, HALF_UP rounding to 2 decimal places.");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Select an option (0-5): ");
            if (choice == null) {
                out.println();
                out.println(style.warn("End of input detected. Exiting cleanly."));
                break;
            }

            switch (choice.trim()) {
                case "1" -> performConversionLoop(ConversionDirection.CELSIUS_TO_FAHRENHEIT);
                case "2" -> performConversionLoop(ConversionDirection.FAHRENHEIT_TO_CELSIUS);
                case "3" -> printHistory();
                case "4" -> clearHistory();
                case "5" -> toggleColors();
                case "0" -> {
                    running = false;
                    out.println(style.success("Exiting Temperature Converter. Goodbye!"));
                }
                default -> out.println(style.error("Invalid choice. Please enter a number from 0 to 5."));
            }
        }
    }

    public List<ConversionRecord> getHistory() {
        return List.copyOf(history);
    }

    private void printMenu() {
        out.println();
        out.println(style.heading("--- CONVERTER MENU ---"));
        out.println("  1. Convert Celsius (°C) to Fahrenheit (°F)");
        out.println("  2. Convert Fahrenheit (°F) to Celsius (°C)");
        out.println("  3. View session history (" + history.size() + " conversion(s))");
        out.println("  4. Clear session history");
        out.println("  5. Toggle ANSI Colors (currently: " + (style.isColorEnabled() ? "ON" : "OFF") + ")");
        out.println("  0. Exit");
    }

    private void performConversionLoop(ConversionDirection direction) {
        boolean again = true;
        while (again) {
            BigDecimal minValue = (direction == ConversionDirection.CELSIUS_TO_FAHRENHEIT)
                    ? TemperatureConverter.ABSOLUTE_ZERO_CELSIUS
                    : TemperatureConverter.ABSOLUTE_ZERO_FAHRENHEIT;
            BigDecimal input = promptTemperature(
                    "Enter temperature in " + direction.getFromUnit()
                            + " (min " + minValue.toPlainString() + " " + direction.getFromUnit() + "): ",
                    direction);
            if (input == null) {
                out.println(style.warn("Input ended. Returning to menu."));
                return;
            }

            BigDecimal output = TemperatureConverter.convert(input, direction);
            history.add(new ConversionRecord(direction, input, output, LocalDateTime.now()));

            out.println(style.success(
                    TemperatureConverter.formatTemperature(input, direction.getFromUnit())
                            + " = "
                            + TemperatureConverter.formatTemperature(output, direction.getToUnit())));

            Boolean repeat = promptYesNo("Convert another " + direction.getLabel() + " value? (y/n): ");
            again = Boolean.TRUE.equals(repeat);
        }
    }

    private BigDecimal promptTemperature(String prompt, ConversionDirection direction) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            try {
                BigDecimal parsed = TemperatureConverter.parseFiniteDecimal(raw);
                if (parsed.abs().compareTo(MAX_MAGNITUDE) > 0) {
                    out.println(style.error("Magnitude exceeds supported display limit (+/- 1e12)."));
                    continue;
                }
                TemperatureConverter.convert(parsed, direction);
                return parsed;
            } catch (IllegalArgumentException ex) {
                out.println(style.error(ex.getMessage()));
            }
        }
    }

    private void printHistory() {
        out.println();
        out.println(style.heading("--- SESSION CONVERSION HISTORY ---"));
        if (history.isEmpty()) {
            out.println("  (No conversions recorded in this session.)");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            ConversionRecord r = history.get(i);
            out.printf(Locale.ROOT, "  %2d. [%s] %s -> %s%n",
                    i + 1,
                    r.timestamp().format(TIME_FORMAT),
                    TemperatureConverter.formatTemperature(r.inputValue(), r.direction().getFromUnit()),
                    TemperatureConverter.formatTemperature(r.outputValue(), r.direction().getToUnit()));
        }
    }

    private void clearHistory() {
        history.clear();
        out.println(style.success("Session history cleared."));
    }

    private Boolean promptYesNo(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            String normalized = raw.trim().toLowerCase(Locale.ROOT);
            if ("y".equals(normalized) || "yes".equals(normalized)) {
                return true;
            }
            if ("n".equals(normalized) || "no".equals(normalized)) {
                return false;
            }
            out.println(style.error("Please enter 'y' or 'n'."));
        }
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
