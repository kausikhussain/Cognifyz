package com.cognifyz.lab.task06.export;

import com.cognifyz.lab.task06.service.ScrapeException;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

/**
 * Validates export filenames and keeps all exported files strictly inside the configured output directory.
 */
public final class ExportPathValidator {
    private ExportPathValidator() {
    }

    /**
     * Resolves a safe export target path inside {@code outputDir}, rejecting traversal attempts.
     */
    public static Path resolveSafeExportPath(Path outputDir, String rawName, String defaultName, String extension) {
        Objects.requireNonNull(outputDir, "outputDir must not be null");
        String trimmed = (rawName == null) ? "" : rawName.trim();
        String chosen = trimmed.isEmpty() ? defaultName : trimmed;

        if (chosen.contains("..") || chosen.contains("/") || chosen.contains("\\") || chosen.contains(":")) {
            throw new ScrapeException(
                    "Invalid export filename '" + chosen + "'. Provide a plain filename without directory paths.");
        }

        String lowerExt = extension.toLowerCase(Locale.ROOT);
        if (!chosen.toLowerCase(Locale.ROOT).endsWith(lowerExt)) {
            chosen = chosen + extension;
        }

        Path baseDir = outputDir.toAbsolutePath().normalize();
        Path resolved = baseDir.resolve(chosen).normalize();
        if (!resolved.startsWith(baseDir)) {
            throw new ScrapeException("Export path escapes the output directory: " + chosen);
        }
        return resolved;
    }
}
