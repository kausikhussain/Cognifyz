# Task 03 — In-Memory CRUD Task Manager

- **Level:** Level 2 — Intermediate
- **Official Objective:** Implement Create, Read, Update, and Delete operations using arrays or lists (`ArrayList`) for data storage.
- **Entry Point:** `com.cognifyz.lab.task03.CrudManagerApp`

> **Purely in-memory:** Task 03 depends only on `task-manager-core` and wires `InMemoryTaskRepository` (`ArrayList`). It has zero Jackson or file I/O dependencies.

## Features

- Create tasks (validates non-blank title ≤ 120 chars, description ≤ 1000 chars, strict `uuuu-MM-dd` due dates)
- Read all tasks (formatted table view with graceful empty state) or single task details by ID
- Update any field while preserving untouched values (`-` clears optional description/due date); automatically updates `updatedAt`
- Delete with confirmation prompt; deleted IDs are never reused
- Search by title, filter by status (`Pending`, `In Progress`, `Completed`), and sort by ID / created / updated / due date / priority

## Build & Run

```bash
./mvnw -pl modules/task-03-crud-manager -am verify
java -jar modules/task-03-crud-manager/target/task-03-crud-manager-1.0.0.jar
```

*(Shaded JAR bundles `task-manager-core` so it runs standalone.)*

## Known Limitations

- Data is held in memory only and cleared when the process exits (see Task 05 for persistent JSON storage).

## Learning Outcomes

Repository pattern, layered architecture, defensive copying, strict `java.time` parsing, reusable shared Maven modules.
