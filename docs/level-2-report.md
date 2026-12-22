# Level 2 Report — Intermediate (Task 03 & Task 04)

## 1. Introduction
Level 2 moves from standalone algorithms into structured object-oriented application design: reusable layered architecture, `ArrayList` CRUD management, strict temporal parsing, and exact decimal arithmetic.

## 2. Official Objectives (`SOFTWARE DEVELOPMENT.pdf`)
- **Task 03 (p. 8):** Implement Create, Read, Update, and Delete operations on a list of tasks with a `Task` class.
- **Task 04 (p. 9):** Build a temperature converter enabling users to input temperatures and choose direction between Fahrenheit and Celsius.

## 3. Technical Approach & Implementation Details

### Shared Core (`modules/task-manager-core`) & Task 03 (`modules/task-03-crud-manager`)
- **Architecture:** `model` (`Task`, `Priority`, `TaskStatus`, `TaskValidationException`) → `repository` (`TaskRepository` interface, `InMemoryTaskRepository` backed by `ArrayList`) → `service` (`TaskService` with injectable `Clock`, `TaskUpdateRequest`, `SortOption`) → `ui` (`TaskManagerConsole` parameterized by `Config`).
- **Task attributes:** `id`, `title` (≤ 120 chars), `description` (≤ 1000 chars), `priority`, `status`, `dueDate` (strict `uuuu-MM-dd` rejecting `2026-02-30`), `createdAt`, `updatedAt`.
- **Important boundary:** Task 03 wires `InMemoryTaskRepository` exclusively (zero Jackson, zero file I/O) and packages as a standalone shaded JAR.
- **Defect caught & fixed:** `TaskServiceTest` discovered `nextId++` ran before `new Task(...)` validated fields; fixed both repositories to validate before incrementing `nextId`.

### Task 04 — `modules/task-04-temperature-converter`
- **Precision policy:** Upgraded to `BigDecimal` using `MathContext.DECIMAL64` (16 significant digits) internally and `setScale(2, RoundingMode.HALF_UP)` for display, normalizing negative zero to `0.00`.
- **Validation:** Rejects blank, non-numeric, `NaN`, `Infinity`, `-Infinity`, `Inf`, values below absolute zero (`-273.15 °C` / `-459.67 °F`), and magnitudes above `±1e12` in console input.
- **Features:** Repeat conversions, view/clear session history, clean exit, EOF handling.

## 4. Testing, Coverage & Evidence
- **`task-manager-core` + `task-03-crud-manager`:** 7 / 7 JUnit 5 tests passing (`TaskService`: 92.4%, `Task`: 92.9%, `InMemoryTaskRepository`: 88.5%, core module total incl. `TaskManagerConsole`: 77.7% line coverage).
- **`task-04-temperature-converter`:** 7 / 7 JUnit 5 tests passing (`TemperatureConverter`: **100%**, module total: **90.6%** line coverage).
- **Checkstyle:** 0 violations.
- **Transcripts:** [`evidence/level-2/task-03-demo.txt`](../evidence/level-2/task-03-demo.txt) and [`evidence/level-2/task-04-demo.txt`](../evidence/level-2/task-04-demo.txt).

## 5. Limitations & Conclusion
Both Level 2 apps keep state in memory only by design (Task 05 adds JSON persistence without changing `TaskService`). Kelvin conversion is intentionally omitted as out of scope.
