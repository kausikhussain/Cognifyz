package com.cognifyz.lab.task01;

/**
 * Lightweight console styling helper with optional ANSI color support.
 * Colors are automatically disabled when stdout is not an interactive terminal,
 * when {@code NO_COLOR} is set, or when toggled off explicitly.
 */
public final class ConsoleStyle {
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";

    private boolean colorEnabled;

    public ConsoleStyle(boolean colorEnabled) {
        this.colorEnabled = colorEnabled;
    }

    public static boolean detectDefaultColorSupport(String[] args) {
        for (String arg : args) {
            if ("--no-color".equalsIgnoreCase(arg)) {
                return false;
            }
            if ("--color".equalsIgnoreCase(arg)) {
                return true;
            }
        }
        String noColor = System.getenv("NO_COLOR");
        if (noColor != null && !noColor.isEmpty()) {
            return false;
        }
        return System.console() != null;
    }

    public boolean isColorEnabled() {
        return colorEnabled;
    }

    public void setColorEnabled(boolean colorEnabled) {
        this.colorEnabled = colorEnabled;
    }

    public String banner(String title, String subtitle) {
        String line = "============================================================";
        StringBuilder sb = new StringBuilder();
        sb.append(wrap(CYAN + BOLD, line)).append(System.lineSeparator());
        sb.append(wrap(CYAN + BOLD, center(title, line.length()))).append(System.lineSeparator());
        if (subtitle != null && !subtitle.isBlank()) {
            sb.append(wrap(CYAN, center(subtitle, line.length()))).append(System.lineSeparator());
        }
        sb.append(wrap(CYAN + BOLD, line));
        return sb.toString();
    }

    public String success(String message) {
        return wrap(GREEN, "[OK] " + message);
    }

    public String warn(String message) {
        return wrap(YELLOW, "[!] " + message);
    }

    public String error(String message) {
        return wrap(RED, "[ERROR] " + message);
    }

    public String heading(String text) {
        return wrap(BOLD + CYAN, text);
    }

    private String wrap(String ansiPrefix, String text) {
        if (!colorEnabled) {
            return text;
        }
        return ansiPrefix + text + RESET;
    }

    private static String center(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int pad = (width - text.length()) / 2;
        return " ".repeat(pad) + text;
    }
}
