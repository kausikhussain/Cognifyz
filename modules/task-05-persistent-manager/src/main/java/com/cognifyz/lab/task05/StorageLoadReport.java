package com.cognifyz.lab.task05;

import java.nio.file.Path;
import java.util.List;

/**
 * Summary returned after loading {@code data/tasks.json} on startup.
 */
public record StorageLoadReport(
        int loadedCount,
        int skippedInvalidRecords,
        boolean corruptedFile,
        Path backupPath,
        List<String> warnings
) {
    public StorageLoadReport {
        warnings = List.copyOf(warnings);
    }

    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
}
