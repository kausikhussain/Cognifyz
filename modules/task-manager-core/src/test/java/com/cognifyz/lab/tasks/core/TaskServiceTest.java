package com.cognifyz.lab.tasks.core;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;
import com.cognifyz.lab.tasks.core.model.TaskValidationException;
import com.cognifyz.lab.tasks.core.repository.InMemoryTaskRepository;
import com.cognifyz.lab.tasks.core.service.SortOption;
import com.cognifyz.lab.tasks.core.service.TaskService;
import com.cognifyz.lab.tasks.core.service.TaskUpdateRequest;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceTest {

    private static final class MutableClock extends Clock {
        private Instant current;

        MutableClock(Instant initial) {
            this.current = initial;
        }

        void advanceMinutes(long minutes) {
            this.current = this.current.plusSeconds(minutes * 60);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }

    @Test
    void crudOperationsTrackUpdatedTimestampAndPreserveUntouchedFields() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-21T09:00:00Z"));
        TaskService service = new TaskService(new InMemoryTaskRepository(), clock);

        assertTrue(service.listTasks(SortOption.ID_ASC).isEmpty());

        Task created = service.createTask("Draft Report", "Section 1", Priority.HIGH, LocalDate.of(2026, 12, 25));
        assertEquals(1, created.getId());
        assertEquals(created.getCreatedAt(), created.getUpdatedAt());

        clock.advanceMinutes(30);
        Task updated = service.updateTask(1, new TaskUpdateRequest(
                null, null, false, null, TaskStatus.COMPLETED, null, false));
        assertEquals("Draft Report", updated.getTitle());
        assertEquals("Section 1", updated.getDescription());
        assertEquals(TaskStatus.COMPLETED, updated.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 21, 9, 30), updated.getUpdatedAt());

        Task cleared = service.updateTask(1, new TaskUpdateRequest(
                "Final Report", null, true, Priority.LOW, null, null, true));
        assertEquals("", cleared.getDescription());
        assertNull(cleared.getDueDate());

        assertTrue(service.deleteTask(1));
        assertFalse(service.deleteTask(1));
        assertEquals(0, service.count());
    }

    @Test
    void validatesTitleBoundsAndNeverReusesDeletedIds() {
        TaskService service = new TaskService(new InMemoryTaskRepository());
        assertThrows(TaskValidationException.class, () -> service.createTask("  ", "", Priority.LOW, null));
        assertThrows(TaskValidationException.class,
                () -> service.createTask("x".repeat(Task.MAX_TITLE_LENGTH + 1), "", Priority.LOW, null));
        assertThrows(TaskValidationException.class,
                () -> service.createTask("OK", "x".repeat(Task.MAX_DESCRIPTION_LENGTH + 1), Priority.LOW, null));

        Task t1 = service.createTask("One", "", Priority.LOW, null);
        Task t2 = service.createTask("Two", "", Priority.MEDIUM, null);
        assertTrue(service.deleteTask(t2.getId()));
        Task t3 = service.createTask("Three", "", Priority.HIGH, null);
        assertEquals(1, t1.getId());
        assertEquals(3, t3.getId());
    }

    @Test
    void missingIdSearchFilterAndSortingWorkProperly() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-21T09:00:00Z"));
        TaskService service = new TaskService(new InMemoryTaskRepository(), clock);

        assertTrue(service.getTaskById(99).isEmpty());
        assertFalse(service.deleteTask(99));
        assertThrows(NoSuchElementException.class, () -> service.updateTask(99, TaskUpdateRequest.none()));

        service.createTask("Buy groceries", "Milk", Priority.LOW, LocalDate.of(2026, 12, 28));
        clock.advanceMinutes(10);
        service.createTask("Fix API bug", "Urgent", Priority.HIGH, LocalDate.of(2026, 12, 22));
        clock.advanceMinutes(10);
        service.createTask("Review API docs", "Notes", Priority.MEDIUM, null);

        assertEquals(2, service.searchByTitle("api", SortOption.ID_ASC).size());
        assertEquals(0, service.searchByTitle(" ", SortOption.ID_ASC).size());
        assertEquals(1, service.filterByStatus(TaskStatus.PENDING, SortOption.ID_ASC).stream()
                .filter(t -> t.getPriority() == Priority.HIGH).count());
        assertEquals(List.of(2, 3, 1),
                service.listTasks(SortOption.PRIORITY_DESC).stream().map(Task::getId).toList());
        assertEquals(List.of(2, 1, 3),
                service.listTasks(SortOption.DUE_DATE_ASC).stream().map(Task::getId).toList());
        assertEquals(List.of(3, 2, 1),
                service.listTasks(SortOption.UPDATED_DESC).stream().map(Task::getId).toList());
    }
}
