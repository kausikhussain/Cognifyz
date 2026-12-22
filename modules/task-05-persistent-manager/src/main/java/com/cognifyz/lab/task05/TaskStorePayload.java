package com.cognifyz.lab.task05;

import java.util.List;

/**
 * Root JSON envelope stored in {@code data/tasks.json}.
 */
public record TaskStorePayload(
        int schemaVersion,
        int nextId,
        List<TaskRecordDto> tasks
) {
}
