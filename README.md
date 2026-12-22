<div align="center">

<h1>COGNIFYZ DEVELOPER LAB</h1>
<p><strong>A Cohesive, Production-Minded Java 17 Engineering Portfolio</strong><br/>
Implementing all <strong>6 tasks across all 3 levels</strong> of the Cognifyz Technologies Software Development Internship Program.</p>

<p>
  <a href="https://github.com/kausikhussain/Cognifyz/actions/workflows/ci.yml">
    <img src="https://github.com/kausikhussain/Cognifyz/actions/workflows/ci.yml/badge.svg" alt="CI Build Status" />
  </a>
  <img src="https://img.shields.io/badge/Java-17%2B%20(--release%2017)-ED8B00?logo=openjdk&logoColor=white" alt="Java 17+" />
  <img src="https://img.shields.io/badge/Maven-3.9.11%20Wrapper-C71A36?logo=apachemaven&logoColor=white" alt="Maven 3.9.11" />
  <img src="https://img.shields.io/badge/JUnit%205-5.14.5-25A162?logo=junit5&logoColor=white" alt="JUnit 5.14.5" />
  <img src="https://img.shields.io/badge/Jackson-2.23.1-000000" alt="Jackson 2.23.1" />
  <img src="https://img.shields.io/badge/Jsoup-1.24.1-3E7CB1" alt="Jsoup 1.24.1" />
  <img src="https://img.shields.io/badge/Checkstyle-0%20violations-2EA44F" alt="Checkstyle 0 violations" />
  <img src="https://img.shields.io/badge/Core%20Coverage-90.1%25%20JaCoCo-2EA44F" alt="Core Line Coverage 90.1%" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License" />
  </a>
</p>

<p>
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-portfolio-architecture">Architecture</a> •
  <a href="#-module-catalog">Modules (6/6)</a> •
  <a href="#-security--reliability">Security</a> •
  <a href="#-verified-execution-previews">Live Evidence</a> •
  <a href="#-documentation-hub">Documentation</a>
</p>

</div>

---

> **Disclaimer:** This is an independently developed internship portfolio built from the supplied `SOFTWARE DEVELOPMENT.pdf` programme handbook. It is **not** an official Cognifyz Technologies product.

## ✨ Executive Snapshot

Instead of six disconnected scripts, **Cognifyz Developer Lab** is structured as a single, reproducible **8-module Maven project** that demonstrates genuine engineering progression without unnecessary frameworks (no Spring Boot, no databases, no Docker).

| Tasks Delivered | Automated Tests | Core Business Logic Coverage | Code Style Gate | Build Tool |
| :---: | :---: | :---: | :---: | :---: |
| **6 / 6** *(min. 4 required)* | **63 / 63 Passed** *(offline)* | **90.1%** *(`988 / 1,097` lines)* | **0 Violations** *(Checkstyle 10.26.1)* | **Maven Wrapper 3.9.11** |

<sub>Overall JaCoCo line coverage across all measured classes (including console UIs and offline-excluded `JsoupHttpFetcher`): **76.5%** (`1,894 / 2,477`). All metrics come directly from real Maven Surefire XML and JaCoCo CSV artifacts archived in [`evidence/test-reports/`](evidence/test-reports/).</sub>

---

## 🧭 Progression Roadmap

```mermaid
flowchart LR
    L1["<b>Level 1 · Beginner</b><br/>Control Flow, Loops,<br/>Validation & Testable Logic<br/>(Task 01 · Task 02)"]
    L2["<b>Level 2 · Intermediate</b><br/>Shared OOP Core, ArrayList CRUD<br/>& Exact BigDecimal Math<br/>(Core · Task 03 · Task 04)"]
    L3["<b>Level 3 · Advanced</b><br/>Atomic Jackson JSON Persistence<br/>& SSRF-Hardened Jsoup Scraping<br/>(Task 05 · Task 06)"]
    UL["<b>Unified Lab Shell</b><br/>Optional One-Menu Launcher<br/>(developer-lab-launcher)"]

    L1 --> L2 --> L3 --> UL
```

---

## 📦 Module Catalog

Every task compiles into its own **independently runnable JAR**, has dedicated **JUnit 5 tests**, and includes a focused **module README**.

| Level | Module | What It Delivers | Key Engineering Concept | Tests | Core Coverage |
| :---: | :--- | :--- | :--- | :---: | :---: |
| **L1** | [`task-01-number-game`](modules/task-01-number-game/README.md) | **Number Guessing Game** (Easy / Medium / Hard, hints, scoring, replay) **+** bonus 12-question shuffled **Programming Quiz** | Injectable `Random`, state guards, invalid input never wastes attempts | 16 | `GuessingGame` **95.0%** |
| **L1** | [`task-02-pattern-generator`](modules/task-02-pattern-generator/README.md) | **7 dynamic aligned number patterns** — Increasing, Repeated-Row Pyramid, Inverted Pyramid, Palindromic Pyramid, Diamond, Floyd's, Pascal's | Pure `String`-returning loop generators, exact integer centering, `long` arithmetic | 14 | `PatternGenerator` **100%** |
| **Shared** | [`task-manager-core`](modules/task-manager-core/README.md) | Reusable `Task` entity (`id`, `title`, `description`, `priority`, `status`, `dueDate`, `createdAt`, `updatedAt`), `TaskRepository`, `InMemoryTaskRepository`, `TaskService`, parameterized UI | Dependency inversion & defensive copying shared by Tasks 03 & 05 | 6 | `TaskService` **92.4%** |
| **L2** | [`task-03-crud-manager`](modules/task-03-crud-manager/README.md) | Strictly **in-memory `ArrayList` CRUD** task manager (search, filter, 5 sort modes, confirm delete, non-reused IDs) | Zero file/Jackson deps; strict `uuuu-MM-dd` date validation | 1 | *(wires core)* |
| **L2** | [`task-04-temperature-converter`](modules/task-04-temperature-converter/README.md) | **Celsius ↔ Fahrenheit** converter with repeat loop, validation, and session history | `BigDecimal` (`DECIMAL64` math, `HALF_UP` scale 2), `-0.00` normalization | 7 | `TemperatureConverter` **100%** |
| **L3** | [`task-05-persistent-manager`](modules/task-05-persistent-manager/README.md) | **Persistent JSON CRUD** task manager (`data/tasks.json`, schema v1) reusing `task-manager-core` unchanged | Atomic temp-file move, rollback on failure, write-protected `.bak` recovery | 6 | `JsonFileTaskRepository` **81.7%** |
| **L3** | [`task-06-web-scraper`](modules/task-06-web-scraper/README.md) | **Interactive Jsoup scraper** (`books.toscrape.com`, `quotes.toscrape.com`, generic URL, custom CSS selector/attribute, CSV & JSON export) | SSRF guard, manual redirect validation, `robots.txt`, formula-safe CSV | 12 | Parsers/Exporters **87–100%** |
| **Shell** | [`developer-lab-launcher`](modules/developer-lab-launcher/README.md) | Optional unified console menu launching all 6 tasks in-process | Caller-owned streams (`launch()`), never closes `System.in` | 1 | *(menu shell)* |

---

## 🏛️ Portfolio Architecture

### Task Manager Reuse: In-Memory (Task 03) vs. JSON-Persisted (Task 05)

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
        -List~Task~ tasks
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
    TaskRepository <|.. InMemoryTaskRepository : Task 03 (ArrayList)
    TaskRepository <|.. JsonFileTaskRepository : Task 05 (Jackson JSON)
```

### Task 06 Security & Responsible Scraping Pipeline

```mermaid
flowchart LR
    UI["ScraperConsole"] --> UV["UrlValidator<br/>(http/https, no creds)"]
    UV --> SVC["WebScraperService"]
    SVC --> SSRF["SsrfGuard<br/>(DNS + IP blocklist)"]
    SSRF --> ROB["RobotsTxtChecker<br/>(cached per origin)"]
    ROB --> SAFE["SafeHttpClient<br/>(≤5 redirects, ≤2 MB)"]
    SAFE --> JSOUP["JsoupHttpFetcher<br/>(followRedirects=false, 10 s)"]
    JSOUP --> PARSE["Books / Quotes /<br/>GenericPageScraper"]
    PARSE --> OUT["TableFormatter ·<br/>ExportPathValidator ·<br/>Csv / JsonExporter"]
```

<sub>Full architecture reference: [`docs/architecture.md`](docs/architecture.md)</sub>

---

## 🛡️ Security & Reliability Highlights

| Safeguard | Module | Concrete Protection |
| :--- | :---: | :--- |
| **SSRF Defense** | Task 06 | Blocks `localhost`, `*.local`, `*.internal`, loopback (`127/8`, `::1`), RFC 1918 private (`10/8`, `172.16/12`, `192.168/16`), link-local / cloud metadata (`169.254/16`, `fe80::/10`), CGNAT (`100.64/10`), multicast, IPv6 ULA (`fc00::/7`), and IPv4-mapped IPv6 (`::ffff:x.x.x.x`) **before** probing `/robots.txt` |
| **Safe Redirects** | Task 06 | Disables automatic Jsoup redirects; validates every `Location` hop manually (max 5 hops, rejects loops & internal targets) |
| **Resource Caps & Etiquette** | Task 06 | 10 s timeout, 2 MB UTF-8 body cap, HTTP 2xx + HTML `Content-Type` checks, descriptive User-Agent, 1 s inter-page delay, permission prompt for custom URLs |
| **CSV Formula & Path Defense** | Task 06 | Neutralizes leading `=`, `+`, `-`, `@`, `\t`, `\r` with `'`; RFC 4180 quoting; `ExportPathValidator` blocks `..`, `/`, `\`, `:` traversal |
| **Atomic Persistence & Recovery** | Task 05 | Writes to a sibling temp file, disables Jackson `AUTO_CLOSE_TARGET`, flushes/closes, moves atomically; rolls back memory on error; backs up and **write-protects** malformed JSON |
| **Strict Validation & EOF Safety** | All | Rejects impossible calendar dates (`2026-02-30`), `NaN`/`Infinity`, sub-absolute-zero values, blank/oversized fields, and handles `Ctrl+D` / `Ctrl+Z` cleanly with exit code 0 |

### Real Defects Caught & Fixed by Our Own Tests
1. **Skipped ID bug:** `InMemoryTaskRepository` and `JsonFileTaskRepository` originally incremented `nextId++` *before* `new Task(...)` validated title/description length — fixed both to validate first.
2. **Premature stream close:** Jackson's `writeValue(writer, ...)` auto-closed `BufferedWriter` before explicit `writer.flush()`, throwing `Stream closed` — fixed by disabling `JsonGenerator.Feature.AUTO_CLOSE_TARGET`.
3. **Style enforcement:** Checkstyle 10.26.1 flagged two lines over 140 characters in `QuizQuestionBank.java` — wrapped cleanly.

<sub>Deep dive: [`docs/security-and-responsible-scraping.md`](docs/security-and-responsible-scraping.md) · [`docs/testing-strategy.md`](docs/testing-strategy.md)</sub>

---

## 🚀 Quick Start

**Prerequisites:** JDK **17+** *(verified on Oracle JDK 23.0.1)*. **No global Maven install required** — use the bundled Maven Wrapper.

### 1. Clone, Build, Test, Checkstyle & Coverage

```bash
git clone https://github.com/kausikhussain/Cognifyz.git
cd Cognifyz

# Linux / macOS
./mvnw -B clean verify

# Windows (PowerShell / CMD)
.\mvnw.cmd -B clean verify
```

### 2. Launch All 6 Tasks from One Menu *(optional)*

```bash
java -jar modules/developer-lab-launcher/target/developer-lab-launcher-1.0.0.jar
```

### 3. Run Any Task Independently

```bash
# Level 1 — Beginner
java -jar modules/task-01-number-game/target/task-01-number-game-1.0.0.jar
java -jar modules/task-02-pattern-generator/target/task-02-pattern-generator-1.0.0.jar

# Level 2 — Intermediate
java -jar modules/task-03-crud-manager/target/task-03-crud-manager-1.0.0.jar
java -jar modules/task-04-temperature-converter/target/task-04-temperature-converter-1.0.0.jar

# Level 3 — Advanced (run inside module folder so data/ and output/ stay scoped)
(cd modules/task-05-persistent-manager && java -jar target/task-05-persistent-manager-1.0.0.jar)
(cd modules/task-06-web-scraper && java -jar target/task-06-web-scraper-1.0.0.jar)
```

| Flag | Applies To | Description |
| :--- | :---: | :--- |
| `--no-color` / `--color` | All | Force ANSI color output off/on (`NO_COLOR` env var also respected) |
| `--data-file <path>` | Task 05 | Override default `data/tasks.json` location |
| `--output-dir <path>` | Task 06 | Override default `output/` export folder |
| `--delay-ms <ms>` | Task 06 | Override polite delay between paginated requests (default `1000` ms) |

---

## 🔍 Verified Execution Previews

Every excerpt below is taken verbatim from genuine executions stored under [`evidence/`](evidence/).

<details>
<summary><strong>Level 1 · Task 02 — Aligned Palindromic Pyramid & Pascal's Triangle</strong> (<code>rows = 5</code>)</summary>

```text
--- Palindromic Number Pyramid (rows = 5) ---
        1
      1 2 1
    1 2 3 2 1
  1 2 3 4 3 2 1
1 2 3 4 5 4 3 2 1

--- Pascal's Triangle (rows = 5) ---
    1
   1 1
  1 2 1
 1 3 3 1
1 4 6 4 1
```
Full transcript: [`evidence/level-1/task-02-demo.txt`](evidence/level-1/task-02-demo.txt)
</details>

<details>
<summary><strong>Level 3 · Task 05 — Actual <code>data/tasks.json</code> After Two Separate JVM Restarts</strong></summary>

```json
{
  "schemaVersion" : 1,
  "nextId" : 5,
  "tasks" : [ {
    "id" : 1,
    "title" : "Ship JSON Store",
    "description" : "Use Jackson + atomic move",
    "priority" : "HIGH",
    "status" : "COMPLETED",
    "dueDate" : "2026-12-27",
    "createdAt" : "2026-12-21T22:36:15.0772556",
    "updatedAt" : "2026-12-21T22:36:15.7051921"
  }, {
    "id" : 2,
    "title" : "Draft LinkedIn Post",
    "description" : "Tag @cognifyz-Technologies",
    "priority" : "MEDIUM",
    "status" : "PENDING",
    "dueDate" : "2026-12-30",
    "createdAt" : "2026-12-21T22:36:15.2097203",
    "updatedAt" : "2026-12-21T22:36:15.2097203"
  }, {
    "id" : 4,
    "title" : "Post-Restart Task",
    "description" : "ID must be 4",
    "priority" : "MEDIUM",
    "status" : "PENDING",
    "dueDate" : "2026-12-31",
    "createdAt" : "2026-12-21T22:36:15.772136",
    "updatedAt" : "2026-12-21T22:36:15.772136"
  } ]
}
```
<sub>Notice task `#1` updated (`updatedAt > createdAt`), task `#3` deleted, and the new task assigned **ID `4`** (`nextId: 5`) — IDs are never reused across restarts.</sub>  
Full transcript: [`evidence/level-3/task-05-demo.txt`](evidence/level-3/task-05-demo.txt)
</details>

<details>
<summary><strong>Level 3 · Task 06 — Live Scraping History, SSRF Block & Path-Traversal Block</strong></summary>

```text
[ERROR] Invalid export filename '../evil.csv'. Provide a plain filename without directory paths.
[OK] Exported 20 row(s) to CSV: .../books-page1.csv
[OK] Exported 20 row(s) to JSON: .../books-page1.json
[OK] Exported 20 row(s) to CSV: .../quotes-pages1-2.csv
[OK] Exported 20 row(s) to JSON: .../quotes-pages1-2.json
[ERROR] URL must include http:// or https:// scheme: not-a-url
[ERROR] Blocked non-public address '127.0.0.1' for host '127.0.0.1' (SSRF protection).

--- SCRAPING SESSION HISTORY ---
   1. [22:36:18] Books preset (books.toscrape.com) | https://books.toscrape.com/ | pages=1 | rows=20
   2. [22:36:21] Quotes preset (quotes.toscrape.com) | https://quotes.toscrape.com/ | pages=2 | rows=20
```
Full transcript: [`evidence/level-3/task-06-live-demo.txt`](evidence/level-3/task-06-live-demo.txt) · Exports: [`scraper-exports/`](evidence/level-3/scraper-exports/)
</details>

---

## 📚 Documentation Hub

| Category | Documents |
| :--- | :--- |
| **Standalone Level Reports** | [Level 1 Report](docs/level-1-report.md) · [Level 2 Report](docs/level-2-report.md) · [Level 3 Report](docs/level-3-report.md) |
| **Engineering & Quality** | [Technical Report](docs/technical-report.md) · [Architecture](docs/architecture.md) · [Testing Strategy](docs/testing-strategy.md) · [Test & Coverage Report](docs/test-report.md) · [Security & Scraping](docs/security-and-responsible-scraping.md) |
| **Programme & Setup** | [Internship Overview](docs/internship-overview.md) · [Requirements Traceability](docs/requirements-traceability.md) · [Setup & Execution](docs/setup-and-execution.md) · [Learning Outcomes](docs/learning-outcomes.md) |
| **Presentation & Review** | [Viva Q&A Notes](docs/viva-notes.md) · [Demo Script (4.5–5.5 min)](docs/demonstration-script.md) · [Video Storyboard](docs/video-storyboard.md) · [LinkedIn Post Draft](docs/linkedin-post.md) · [Screenshots Checklist](evidence/screenshots/README.md) · [Final Checklist](docs/final-submission-checklist.md) |

---

<details>
<summary><strong>🗂️ Complete Repository Tree</strong></summary>

```text
Cognifyz/
├── README.md
├── pom.xml                                  # Parent + aggregator (8 modules)
├── mvnw / mvnw.cmd / .mvn/                  # Maven Wrapper 3.9.11
├── checkstyle.xml                           # Checkstyle 10.26.1 ruleset
├── .gitattributes / .gitignore / LICENSE
├── .github/workflows/ci.yml                 # GitHub Actions CI (Temurin JDK 17)
├── modules/
│   ├── task-01-number-game/                 # Level 1 · Guessing game (+ bonus quiz)
│   ├── task-02-pattern-generator/           # Level 1 · 7 loop-driven patterns
│   ├── task-manager-core/                   # Shared domain, repo interface, service, UI
│   ├── task-03-crud-manager/                # Level 2 · In-memory ArrayList CRUD
│   ├── task-04-temperature-converter/       # Level 2 · BigDecimal C <-> F converter
│   ├── task-05-persistent-manager/          # Level 3 · Jackson JSON persistence
│   ├── task-06-web-scraper/                 # Level 3 · Jsoup + SSRF guard + exports
│   └── developer-lab-launcher/              # Optional unified console menu
├── docs/                                    # 17 reports, guides, and submission docs
├── evidence/
│   ├── level-1/                             # Real CLI transcripts (Tasks 01 & 02)
│   ├── level-2/                             # Real CLI transcripts (Tasks 03 & 04)
│   ├── level-3/                             # Real transcripts, demo-tasks.json, exports
│   ├── launcher-demo.txt                    # Unified launcher live verification
│   ├── screenshots/README.md                # Manual screenshot checklist
│   └── test-reports/                        # 18 Surefire XML + 8 JaCoCo CSV artifacts
└── scripts/
    ├── run-all-tests.bat
    ├── run-all-tests.sh
    └── verify-project.sh
```

</details>

---

## 🛠️ Tech Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| Language | Java (`--release 17`, verified on JDK 23.0.1) | 17+ |
| Build & Reproducibility | Apache Maven Wrapper | 3.9.11 |
| Unit & Integration Testing | JUnit 5 (`org.junit:junit-bom`) | 5.14.5 |
| JSON Serialization | Jackson (`databind` + `datatype-jsr310`) | 2.23.1 |
| HTML Parsing | Jsoup | 1.24.1 |
| Code Style | Checkstyle (`maven-checkstyle-plugin:3.6.0`) | 10.26.1 |
| Code Coverage | JaCoCo (`jacoco-maven-plugin`) | 0.8.16 |
| Continuous Integration | GitHub Actions (`temurin` JDK 17) | [`ci.yml`](.github/workflows/ci.yml) |

---

## ⚠️ Known Limitations

- **Task 06 static HTML only:** Jsoup parses server-rendered HTML and does not execute client-side JavaScript. `robots.txt` handles prefix `Allow`/`Disallow` without path globs or `Crawl-delay`.
- **Task 05 single-process storage:** Uses atomic file replacement without cross-process OS file locking.
- **Tasks 01–04 in-memory state:** Session scores, tasks, and conversion history reset on exit by design.
- **Manual artifacts pending:** PNG screenshots, the recorded demo video, LinkedIn publishing, and the official Cognifyz submission form are manual steps tracked in [`docs/final-submission-checklist.md`](docs/final-submission-checklist.md).

---

## 🙏 Acknowledgements

- Programme handbook: **Cognifyz Technologies** — Software Development Internship (`SOFTWARE DEVELOPMENT.pdf`).
- Practice scraping targets used in live verification: [Books to Scrape](https://books.toscrape.com/) and [Quotes to Scrape](https://quotes.toscrape.com/).
- Open-source libraries: [JUnit 5](https://junit.org/junit5/), [Jackson](https://github.com/FasterXML/jackson), [Jsoup](https://jsoup.org/), [Checkstyle](https://checkstyle.org/), and [JaCoCo](https://www.jacoco.org/jacoco/).

---

<div align="center">
  <sub>Built with discipline, clean abstractions, and real verification · <strong>Cognifyz Developer Lab</strong></sub><br/>
  <sub>#CognifyzTechnologies &nbsp;·&nbsp; #Cognifyz &nbsp;·&nbsp; #CognifyzTech</sub>
</div>
