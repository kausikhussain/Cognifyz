package com.cognifyz.lab.tasks.core.ui;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;
import com.cognifyz.lab.tasks.core.model.TaskValidationException;
import com.cognifyz.lab.tasks.core.service.SortOption;
import com.cognifyz.lab.tasks.core.service.TaskService;
import com.cognifyz.lab.tasks.core.service.TaskUpdateRequest;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Reusable interactive console interface shared by Task 03 (in-memory) and Task 05 (JSON-persisted).
 * Catches runtime exceptions thrown by storage repositories honestly so users are never shown false success.
 */
public class TaskManagerConsole {
    private static final DateTimeFormatter STRICT_DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DISPLAY_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Presentation configuration allowing Task 03 and Task 05 to share UI logic cleanly.
     */
    public record Config(
            String title,
            String subtitle,
            String notice,
            String mutationSuccessSuffix,
            Supplier<List<String>> storageInfoSupplier
    ) {
    }

    private final Scanner scanner;
    private final PrintStream out;
    private final TaskService service;
    private final ConsoleStyle style;
    private final Config config;
    private SortOption currentSort = SortOption.ID_ASC;
    private boolean priorityCancelled;
    private boolean statusCancelled;

    public TaskManagerConsole(Scanner scanner, PrintStream out, TaskService service, ConsoleStyle style, Config config) {
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.style = Objects.requireNonNull(style, "style must not be null");
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    public static LocalDate parseStrictDate(String raw) {
        return LocalDate.parse(raw.trim(), STRICT_DATE);
    }

    public void run() {
        out.println(style.banner(config.title(), config.subtitle()));
        if (config.notice() != null && !config.notice().isBlank()) {
            out.println(config.notice());
        }

        boolean hasStorageInfo = config.storageInfoSupplier() != null;
        int maxMenu = hasStorageInfo ? 10 : 9;
        boolean running = true;

        while (running) {
            printMenu(hasStorageInfo);
            String choice = readLine("Select an option (0-" + maxMenu + "): ");
            if (choice == null) {
                out.println();
                out.println(style.warn("End of input detected. Exiting cleanly."));
                break;
            }

            switch (choice.trim()) {
                case "1" -> handleCreate();
                case "2" -> handleList();
                case "3" -> handleViewById();
                case "4" -> handleUpdate();
                case "5" -> handleDelete();
                case "6" -> handleSearch();
                case "7" -> handleFilter();
                case "8" -> handleChangeSort();
                case "9" -> {
                    if (hasStorageInfo) {
                        handleStorageInfo();
                    } else {
                        toggleColors();
                    }
                }
                case "10" -> {
                    if (hasStorageInfo) {
                        toggleColors();
                    } else {
                        out.println(style.error("Invalid choice. Enter a number from 0 to " + maxMenu + "."));
                    }
                }
                case "0" -> {
                    running = false;
                    out.println(style.success("Exiting " + config.title() + ". Goodbye!"));
                }
                default -> out.println(style.error("Invalid choice. Enter a number from 0 to " + maxMenu + "."));
            }
        }
    }

    private void printMenu(boolean hasStorageInfo) {
        out.println();
        out.println(style.heading("--- TASK MENU (" + service.count() + " tasks | sort: " + currentSort.getLabel() + ") ---"));
        out.println("  1. Create a new task");
        out.println("  2. List all tasks (table view)");
        out.println("  3. View task details by ID");
        out.println("  4. Update an existing task");
        out.println("  5. Delete a task");
        out.println("  6. Search tasks by title");
        out.println("  7. Filter tasks by status");
        out.println("  8. Change sort order");
        if (hasStorageInfo) {
            out.println("  9. Show JSON storage info");
            out.println(" 10. Toggle ANSI Colors (currently: " + (style.isColorEnabled() ? "ON" : "OFF") + ")");
        } else {
            out.println("  9. Toggle ANSI Colors (currently: " + (style.isColorEnabled() ? "ON" : "OFF") + ")");
        }
        out.println("  0. Exit");
    }

    private void handleCreate() {
        out.println();
        out.println(style.heading("--- CREATE TASK ---"));
        String title = promptNonBlank("Title (required): ");
        if (title == null) {
            return;
        }
        String description = readLine("Description (optional, Enter to skip): ");
        if (description == null) {
            return;
        }
        Priority priority = promptPriority("Priority (1=Low, 2=Medium, 3=High) [default: Medium]: ", true);
        if (priority == null) {
            return;
        }
        Optional<LocalDate> dueDate = promptOptionalDate("Due date (YYYY-MM-DD, optional, Enter to skip): ");
        if (dueDate == null) {
            return;
        }

        try {
            Task created = service.createTask(title, description, priority, dueDate.orElse(null));
            out.println(style.success("Created task #" + created.getId() + ": " + created.getTitle()
                    + config.mutationSuccessSuffix()));
        } catch (TaskValidationException | IllegalStateException ex) {
            out.println(style.error("Task could not be created: " + ex.getMessage()));
        } catch (RuntimeException ex) {
            out.println(style.error("Task was NOT saved: " + ex.getMessage()));
        }
    }

    private void handleList() {
        out.println();
        List<Task> tasks = service.listTasks(currentSort);
        out.println(style.heading("--- ALL TASKS (" + tasks.size() + ") ---"));
        printTaskTable(tasks);
    }

    private void handleViewById() {
        Integer id = promptTaskId("Enter task ID to view: ");
        if (id == null) {
            return;
        }
        Optional<Task> found = service.getTaskById(id);
        if (found.isEmpty()) {
            out.println(style.warn("No task found with ID " + id + "."));
            return;
        }
        printTaskDetail(found.get());
    }

    private void handleUpdate() {
        if (service.count() == 0) {
            out.println(style.warn("No tasks available to update."));
            return;
        }
        Integer id = promptTaskId("Enter task ID to update: ");
        if (id == null) {
            return;
        }
        Optional<Task> existingOpt = service.getTaskById(id);
        if (existingOpt.isEmpty()) {
            out.println(style.warn("No task found with ID " + id + "."));
            return;
        }
        Task existing = existingOpt.get();
        out.println(style.heading("--- UPDATE TASK #" + existing.getId() + " ---"));
        out.println("Press Enter to keep the current value. Type '-' to clear optional fields.");

        String titleRaw = readLine("New title [" + existing.getTitle() + "]: ");
        if (titleRaw == null) {
            return;
        }
        String newTitle = titleRaw.isBlank() ? null : titleRaw.trim();

        String descPreview = existing.getDescription().isEmpty() ? "(none)" : singleLine(existing.getDescription());
        String descRaw = readLine("New description [" + descPreview + "]: ");
        if (descRaw == null) {
            return;
        }
        boolean clearDesc = "-".equals(descRaw.trim());
        String newDesc = (descRaw.isBlank() || clearDesc) ? null : descRaw;

        Priority newPriority = promptPriorityUpdate(existing.getPriority());
        if (priorityCancelled) {
            return;
        }
        TaskStatus newStatus = promptStatusUpdate(existing.getStatus());
        if (statusCancelled) {
            return;
        }
        DueDatePatch duePatch = promptDueDateUpdate(existing.getDueDate());
        if (duePatch == null) {
            return;
        }

        TaskUpdateRequest request = new TaskUpdateRequest(
                newTitle, newDesc, clearDesc, newPriority, newStatus, duePatch.value(), duePatch.clear());
        try {
            Task updated = service.updateTask(id, request);
            out.println(style.success("Updated task #" + updated.getId() + config.mutationSuccessSuffix()));
            printTaskDetail(updated);
        } catch (TaskValidationException | NoSuchElementException ex) {
            out.println(style.error(ex.getMessage()));
        } catch (RuntimeException ex) {
            out.println(style.error("Update was NOT saved: " + ex.getMessage()));
        }
    }

    private void handleDelete() {
        if (service.count() == 0) {
            out.println(style.warn("No tasks available to delete."));
            return;
        }
        Integer id = promptTaskId("Enter task ID to delete: ");
        if (id == null) {
            return;
        }
        Optional<Task> existingOpt = service.getTaskById(id);
        if (existingOpt.isEmpty()) {
            out.println(style.warn("No task found with ID " + id + "."));
            return;
        }
        Task existing = existingOpt.get();
        Boolean confirmed = promptYesNo("Delete task #" + existing.getId() + " ('" + existing.getTitle() + "')? (y/n): ");
        if (!Boolean.TRUE.equals(confirmed)) {
            out.println(style.warn("Deletion cancelled."));
            return;
        }
        try {
            if (service.deleteTask(id)) {
                out.println(style.success("Deleted task #" + id + " (ID will not be reused)"
                        + config.mutationSuccessSuffix()));
            } else {
                out.println(style.error("Could not delete task #" + id + "."));
            }
        } catch (RuntimeException ex) {
            out.println(style.error("Delete was NOT saved (existing task preserved): " + ex.getMessage()));
        }
    }

    private void handleSearch() {
        String keyword = readLine("Enter title keyword to search: ");
        if (keyword == null) {
            return;
        }
        if (keyword.isBlank()) {
            out.println(style.error("Search keyword cannot be blank."));
            return;
        }
        List<Task> matches = service.searchByTitle(keyword, currentSort);
        out.println(style.heading("--- SEARCH RESULTS FOR '" + keyword.trim() + "' (" + matches.size() + ") ---"));
        printTaskTable(matches);
    }

    private void handleFilter() {
        out.println("Filter by status: 1=Pending, 2=In Progress, 3=Completed");
        String raw = readLine("Status: ");
        if (raw == null) {
            return;
        }
        TaskStatus status = TaskStatus.parse(raw);
        if (status == null) {
            out.println(style.error("Invalid status. Enter 1, 2, or 3 (or name)."));
            return;
        }
        List<Task> filtered = service.filterByStatus(status, currentSort);
        out.println(style.heading("--- TASKS WITH STATUS '" + status.getLabel() + "' (" + filtered.size() + ") ---"));
        printTaskTable(filtered);
    }

    private void handleChangeSort() {
        out.println("Sort options:");
        SortOption[] options = SortOption.values();
        for (int i = 0; i < options.length; i++) {
            out.println("  " + (i + 1) + ". " + options[i].getLabel());
        }
        String raw = readLine("Select sort (1-" + options.length + "): ");
        if (raw == null) {
            return;
        }
        try {
            int idx = Integer.parseInt(raw.trim());
            if (idx >= 1 && idx <= options.length) {
                currentSort = options[idx - 1];
                out.println(style.success("Sort order set to: " + currentSort.getLabel()));
                return;
            }
        } catch (NumberFormatException ignored) {
            // Reported below.
        }
        out.println(style.error("Invalid sort option."));
    }

    private void handleStorageInfo() {
        out.println();
        out.println(style.heading("--- STORAGE INFO ---"));
        for (String line : config.storageInfoSupplier().get()) {
            out.println("  " + line);
        }
    }

    private void printTaskTable(List<Task> tasks) {
        if (tasks.isEmpty()) {
            out.println("  (No tasks found.)");
            return;
        }
        String border = "+----+----------------------------+----------+-------------+------------+------------------+";
        out.println(border);
        out.printf(Locale.ROOT, "| %-2s | %-26s | %-8s | %-11s | %-10s | %-16s |%n",
                "ID", "Title", "Priority", "Status", "Due Date", "Updated");
        out.println(border);
        for (Task task : tasks) {
            out.printf(Locale.ROOT, "| %-2d | %-26s | %-8s | %-11s | %-10s | %-16s |%n",
                    task.getId(),
                    truncate(singleLine(task.getTitle()), 26),
                    task.getPriority().getLabel(),
                    task.getStatus().getLabel(),
                    task.getDueDate() == null ? "-" : task.getDueDate().toString(),
                    task.getUpdatedAt().format(DISPLAY_TIMESTAMP));
        }
        out.println(border);
    }

    private void printTaskDetail(Task task) {
        out.println();
        out.println(style.heading("--- TASK DETAILS ---"));
        out.println("  ID:          " + task.getId());
        out.println("  Title:       " + task.getTitle());
        out.println("  Description: " + (task.getDescription().isEmpty() ? "(none)" : task.getDescription()));
        out.println("  Priority:    " + task.getPriority().getLabel());
        out.println("  Status:      " + task.getStatus().getLabel());
        out.println("  Due Date:    " + (task.getDueDate() == null ? "(none)" : task.getDueDate()));
        out.println("  Created At:  " + task.getCreatedAt().format(DISPLAY_TIMESTAMP));
        out.println("  Updated At:  " + task.getUpdatedAt().format(DISPLAY_TIMESTAMP));
    }

    private Priority promptPriority(String prompt, boolean defaultToMedium) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            if (raw.isBlank() && defaultToMedium) {
                return Priority.MEDIUM;
            }
            Priority parsed = Priority.parse(raw);
            if (parsed != null) {
                return parsed;
            }
            out.println(style.error("Invalid priority. Use 1/Low, 2/Medium, or 3/High."));
        }
    }

    private Priority promptPriorityUpdate(Priority current) {
        priorityCancelled = false;
        while (true) {
            String raw = readLine("New priority (1=Low, 2=Medium, 3=High) [" + current.getLabel() + "]: ");
            if (raw == null) {
                priorityCancelled = true;
                return null;
            }
            if (raw.isBlank()) {
                return null;
            }
            Priority parsed = Priority.parse(raw);
            if (parsed != null) {
                return parsed;
            }
            out.println(style.error("Invalid priority. Press Enter to keep or enter 1-3."));
        }
    }

    private TaskStatus promptStatusUpdate(TaskStatus current) {
        statusCancelled = false;
        while (true) {
            String raw = readLine("New status (1=Pending, 2=In Progress, 3=Completed) [" + current.getLabel() + "]: ");
            if (raw == null) {
                statusCancelled = true;
                return null;
            }
            if (raw.isBlank()) {
                return null;
            }
            TaskStatus parsed = TaskStatus.parse(raw);
            if (parsed != null) {
                return parsed;
            }
            out.println(style.error("Invalid status. Press Enter to keep or enter 1-3."));
        }
    }

    private Optional<LocalDate> promptOptionalDate(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            if (raw.isBlank()) {
                return Optional.empty();
            }
            try {
                return Optional.of(parseStrictDate(raw));
            } catch (DateTimeParseException ex) {
                out.println(style.error("Invalid date '" + raw.trim() + "'. Use strict YYYY-MM-DD format."));
            }
        }
    }

    private record DueDatePatch(LocalDate value, boolean clear) {
    }

    private DueDatePatch promptDueDateUpdate(LocalDate current) {
        String label = (current == null) ? "(none)" : current.toString();
        while (true) {
            String raw = readLine("New due date (YYYY-MM-DD, '-' to clear) [" + label + "]: ");
            if (raw == null) {
                return null;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                return new DueDatePatch(null, false);
            }
            if ("-".equals(trimmed)) {
                return new DueDatePatch(null, true);
            }
            try {
                return new DueDatePatch(parseStrictDate(trimmed), false);
            } catch (DateTimeParseException ex) {
                out.println(style.error("Invalid date '" + trimmed + "'. Use strict YYYY-MM-DD format."));
            }
        }
    }

    private String promptNonBlank(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            if (!raw.isBlank()) {
                return raw.trim();
            }
            out.println(style.error("This field cannot be blank."));
        }
    }

    private Integer promptTaskId(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                out.println(style.error("Task ID cannot be blank."));
                continue;
            }
            try {
                int id = Integer.parseInt(trimmed);
                if (id <= 0) {
                    out.println(style.error("Task ID must be a positive integer."));
                    continue;
                }
                return id;
            } catch (NumberFormatException ex) {
                out.println(style.error("'" + trimmed + "' is not a valid integer ID."));
            }
        }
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

    private static String singleLine(String text) {
        return text.replace("\r", " ").replace("\n", " ");
    }

    private static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
