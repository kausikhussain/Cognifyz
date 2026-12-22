# Automated Test & Coverage Report

All numbers below come directly from the real Maven Surefire XML reports and JaCoCo CSV files copied into `evidence/test-reports/` after `./mvnw.cmd -B clean verify` on **2026-12-21** (Windows 11, JDK 23.0.1 targeting `--release 17`, Maven 3.9.11, JUnit 5.14.5, Checkstyle 10.26.1, JaCoCo 0.8.16).

## Summary

- **Reactor Result:** `BUILD SUCCESS` (9 / 9 projects)
- **Checkstyle Violations:** **0**
- **Tests:** **63 executed, 63 passed, 0 failures, 0 errors, 0 skipped**
- **Core Business Logic Line Coverage:** **988 / 1,097 (90.1%)**
- **All Measured Classes (incl. Console UIs & `JsoupHttpFetcher`):** **1,894 / 2,477 (76.5%)**

## Surefire Test Suites

| Test Class | Module | Tests | Failures | Errors | Skipped | Time (s) |
|---|---|---:|---:|---:|---:|---:|
| `GameConsoleTest` | `task-01-number-game` | 2 | 0 | 0 | 0 | 0.167 |
| `GameReplayAndBoundsTest` | `task-01-number-game` | 2 | 0 | 0 | 0 | 0.014 |
| `GuessingGameTest` | `task-01-number-game` | 8 | 0 | 0 | 0 | 0.040 |
| `QuizSessionTest` | `task-01-number-game` | 4 | 0 | 0 | 0 | 0.018 |
| `PatternConsoleTest` | `task-02-pattern-generator` | 2 | 0 | 0 | 0 | 0.174 |
| `PatternGeneratorTest` | `task-02-pattern-generator` | 11 | 0 | 0 | 0 | 0.039 |
| `PatternMultiDimensionTest` | `task-02-pattern-generator` | 1 | 0 | 0 | 0 | 0.008 |
| `TaskManagerConsoleTest` | `task-manager-core` | 3 | 0 | 0 | 0 | 0.253 |
| `TaskServiceTest` | `task-manager-core` | 3 | 0 | 0 | 0 | 0.035 |
| `CrudManagerSmokeTest` | `task-03-crud-manager` | 1 | 0 | 0 | 0 | 0.193 |
| `TemperatureConsoleTest` | `task-04-temperature-converter` | 2 | 0 | 0 | 0 | 0.243 |
| `TemperatureConverterTest` | `task-04-temperature-converter` | 5 | 0 | 0 | 0 | 0.042 |
| `JsonFileTaskRepositoryTest` | `task-05-persistent-manager` | 5 | 0 | 0 | 0 | 1.162 |
| `PersistentManagerSmokeTest` | `task-05-persistent-manager` | 1 | 0 | 0 | 0 | 0.058 |
| `SafeHttpClientTest` | `task-06-web-scraper` | 3 | 0 | 0 | 0 | 0.134 |
| `ScraperSuiteTest` | `task-06-web-scraper` | 6 | 0 | 0 | 0 | 0.994 |
| `SsrfGuardTest` | `task-06-web-scraper` | 3 | 0 | 0 | 0 | 0.017 |
| `LauncherConsoleTest` | `developer-lab-launcher` | 1 | 0 | 0 | 0 | 0.178 |
| **Total** | **8 modules** | **63** | **0** | **0** | **0** | — |

## JaCoCo Coverage by Module

| Module | Line Covered / Total | Line % | Branch Covered / Total | Branch % | Notes |
|---|---:|---:|---:|---:|---|
| `task-01-number-game` | 242 / 360 | 67.2% | 69 / 133 | 51.9% | `GuessingGame` 95%, `Difficulty` 100%, `QuizQuestionBank` 100% (`GameConsole` lowers total) |
| `task-02-pattern-generator` | 211 / 218 | 96.8% | 102 / 111 | 91.9% | `PatternGenerator` **100%** |
| `task-manager-core` | 407 / 524 | 77.7% | 142 / 251 | 56.6% | `TaskService` 92.4%, `Task` 92.9%, `InMemoryTaskRepository` 88.5% |
| `task-03-crud-manager` | n/a | n/a | n/a | n/a | Contains only `CrudManagerApp` (excluded entry point; tested via `CrudManagerSmokeTest`) |
| `task-04-temperature-converter` | 145 / 160 | 90.6% | 48 / 69 | 69.6% | `TemperatureConverter` **100%** |
| `task-05-persistent-manager` | 159 / 196 | 81.1% | 43 / 62 | 69.4% | `JsonFileTaskRepository` **81.7%** |
| `task-06-web-scraper` | 730 / 1,019 | 71.6% | 380 / 670 | 56.7% | `QuotesScraper`/`CsvExporter`/`JsonExporter` **100%**, `SafeHttpClient` 96.2%, `ExportPathValidator` 92.3%, `BooksScraper` 86.9%, `RobotsTxtPolicy` 80.6%, `SsrfGuard` 78.5% (`JsoupHttpFetcher` 0% offline by design) |
| `developer-lab-launcher` | n/a | n/a | n/a | n/a | Contains only `LauncherApp` & `LauncherConsole` (excluded; tested via `LauncherConsoleTest`) |

Raw reports live in `evidence/test-reports/` (XML + CSV) and locally in `modules/*/target/site/jacoco/index.html`.
