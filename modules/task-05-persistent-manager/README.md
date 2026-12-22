# Task 05 — Persistent CRUD Task Manager (Jackson JSON)

- **Level:** Level 3 — Advanced
- **Official Objective:** Enhance the CRUD application to store task data persistently using file I/O, error handling, and persistence testing.
- **Entry Point:** `com.cognifyz.lab.task05.PersistentManagerApp`

## Architecture

Reuses **all domain logic, validation, sorting, filtering, and console UI** from `task-manager-core`, swapping `InMemoryTaskRepository` (Task 03) for `JsonFileTaskRepository` powered by **Jackson `2.23.1`** (`jackson-databind` + `jackson-datatype-jsr310`).

## Persistence File (`data/tasks.json`)

```json
{
  "schemaVersion" : 1,
  "nextId" : 3,
  "tasks" : [ {
    "id" : 1,
    "title" : "Review docs",
    "description" : "Section 1",
    "priority" : "HIGH",
    "status" : "PENDING",
    "dueDate" : "2026-12-30",
    "createdAt" : "2026-12-21T22:30:00",
    "updatedAt" : "2026-12-21T22:30:00"
  } ]
}
```

## Data Integrity Safeguards

- **Atomic-style writes:** Writes JSON to a sibling temporary file (`Files.createTempFile`), flushes and closes it, then moves it over `data/tasks.json` via `ATOMIC_MOVE` (with `REPLACE_EXISTING` fallback).
- **Rollback on failure:** If disk writing fails, in-memory `tasks` and `nextId` roll back to their previous snapshot and `StorageException` is reported honestly.
- **Missing or empty file:** Starts cleanly at `nextId = 1` and creates parent directories on first save.
- **Malformed JSON protection:** Creates an untouched `.corrupt.<timestamp>.bak` backup copy and enables **write-protection** so subsequent commands cannot silently overwrite the damaged file.
- **Record-level validation:** Skips invalid or duplicate-ID records, backs up the original file, retains valid records, and reports warnings.

## Build & Run

```bash
./mvnw -pl modules/task-05-persistent-manager -am verify
(cd modules/task-05-persistent-manager && java -jar target/task-05-persistent-manager-1.0.0.jar)
```

Optional flags: `--data-file <path>`, `--no-color`, `--color`.

## Known Limitations

- Single-process storage without multi-process OS file locking.

## Learning Outcomes

Repository substitution / dependency inversion, Jackson JSR-310 JSON persistence, atomic temp-file replacement, corruption recovery without data loss, isolated `@TempDir` tests.
