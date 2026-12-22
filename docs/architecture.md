# Architecture

Every diagram below mirrors the actual Maven modules and Java classes inside `modules/`.

## 1. Module Dependency Graph

```mermaid
flowchart TD
    Parent["pom.xml (Parent + Aggregator)"]
    T1["task-01-number-game"]
    T2["task-02-pattern-generator"]
    CORE["task-manager-core"]
    T3["task-03-crud-manager (In-Memory)"]
    T4["task-04-temperature-converter (BigDecimal)"]
    T5["task-05-persistent-manager (Jackson JSON)"]
    T6["task-06-web-scraper (Jsoup + SSRF Guard)"]
    LAUNCHER["developer-lab-launcher (Optional Unified Menu)"]

    T3 --> CORE
    T5 --> CORE
    LAUNCHER --> T1
    LAUNCHER --> T2
    LAUNCHER --> T3
    LAUNCHER --> T4
    LAUNCHER --> T5
    LAUNCHER --> T6
    Parent -.manages.-> T1
    Parent -.manages.-> T2
    Parent -.manages.-> CORE
    Parent -.manages.-> T3
    Parent -.manages.-> T4
    Parent -.manages.-> T5
    Parent -.manages.-> T6
    Parent -.manages.-> LAUNCHER
```

## 2. Shared Task Manager Architecture (Task 03 vs Task 05)

```mermaid
classDiagram
    class TaskManagerConsole {
        -TaskService service
        -Config config
        +run()
    }
    class TaskService {
        -TaskRepository repository
        -Clock clock
        +createTask(...) Task
        +updateTask(...) Task
        +deleteTask(id) boolean
        +searchByTitle(...) List~Task~
        +filterByStatus(...) List~Task~
        +listTasks(SortOption) List~Task~
    }
    class TaskRepository {
        <<interface>>
        +add(...) Task
        +findAll() List~Task~
        +findById(id) Optional~Task~
        +update(Task) Task
        +deleteById(id) boolean
        +count() int
        +getNextId() int
    }
    class InMemoryTaskRepository {
        -List~Task~ tasks (ArrayList)
        -int nextId
    }
    class JsonFileTaskRepository {
        -Path storagePath
        -ObjectMapper objectMapper
        -boolean writeProtected
        +load() StorageLoadReport
        -saveAtomically()
        -createBackup() Path
    }

    TaskManagerConsole --> TaskService
    TaskService --> TaskRepository
    TaskRepository <|.. InMemoryTaskRepository : Task 03
    TaskRepository <|.. JsonFileTaskRepository : Task 05
```

## 3. Web Scraper Execution & Security Pipeline (Task 06)

```mermaid
flowchart LR
    UI["ScraperConsole + TableFormatter"]
    SVC["WebScraperService"]
    UV["UrlValidator (http/https, no creds)"]
    SSRF["SsrfGuard + HostResolver"]
    ROB["RobotsTxtChecker / Policy"]
    SAFE["SafeHttpClient (max 5 redirects, 2 MB cap)"]
    JSOUP["JsoupHttpFetcher (followRedirects=false, 10 s timeout)"]
    PARSE["Books / Quotes / GenericPageScraper"]
    EXVAL["ExportPathValidator (no traversal)"]
    EXP["CsvExporter / JsonExporter (Jackson)"]

    UI --> UV
    UI --> SVC
    SVC --> SSRF
    SVC --> ROB
    ROB --> SAFE
    SVC --> SAFE
    SAFE --> SSRF
    SAFE --> JSOUP
    SVC --> PARSE
    UI --> EXVAL
    EXVAL --> EXP
```

## 4. Testing & Quality Gate Structure

```mermaid
flowchart LR
    M["./mvnw -B clean verify"]
    C["Compile (--release 17)"]
    T["Surefire JUnit 5 (63 offline tests)"]
    CS["Checkstyle 10.26.1 (0 violations)"]
    JC["JaCoCo 0.8.16 (CSV + HTML)"]
    PKG["Executable / Shaded JARs"]

    M --> C --> T --> PKG --> CS --> JC
```

Every task uses injectable boundaries (`Random`, `Clock`, `@TempDir`, `HttpFetcher`, `HostResolver`) so unit and integration tests run offline and deterministically.
