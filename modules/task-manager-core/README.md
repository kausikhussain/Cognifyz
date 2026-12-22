# Shared Module — `task-manager-core`

Reusable task management domain, repository interface, in-memory `ArrayList` repository, service layer, and parameterized console UI shared between **Task 03** (in-memory) and **Task 05** (JSON-persisted).

## Packages

- `com.cognifyz.lab.tasks.core.model` — `Task` (with `id`, `title`, `description`, `priority`, `status`, `dueDate`, `createdAt`, `updatedAt`), `Priority`, `TaskStatus`, `TaskValidationException`
- `com.cognifyz.lab.tasks.core.repository` — `TaskRepository` interface and `InMemoryTaskRepository` (`ArrayList`-backed, monotonic non-reused IDs, defensive copying)
- `com.cognifyz.lab.tasks.core.service` — `TaskService` (injectable `Clock`, CRUD, `searchByTitle`, `filterByStatus`, 5 `SortOption` orders), `TaskUpdateRequest`
- `com.cognifyz.lab.tasks.core.ui` — `ConsoleStyle` and `TaskManagerConsole` (parameterized via `Config` record so Task 03 and Task 05 share UI logic honestly without duplication)

## Why This Module Exists

Task 03 and Task 05 differ solely in **where tasks are stored**, not in domain validation or CRUD rules. Sharing `task-manager-core` demonstrates clean dependency inversion: `TaskService` depends only on the `TaskRepository` interface, allowing `InMemoryTaskRepository` (Task 03) and `JsonFileTaskRepository` (Task 05) to be swapped cleanly.

## Build & Test

```bash
./mvnw -pl modules/task-manager-core verify
```
