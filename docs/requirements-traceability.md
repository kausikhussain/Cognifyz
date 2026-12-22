# Requirements Traceability Matrix

Complete mapping of every objective and step in `SOFTWARE DEVELOPMENT.pdf` to implemented modules, source files, automated tests, and real execution evidence.

## Programme Requirements

| PDF Page | Requirement | Artifact | Status |
|---|---|---|---|
| p. 3 | Academic integrity (original code) | Original Java 17 codebase across `modules/*` | **PASS** |
| p. 3–4 | LinkedIn post with Cognifyz tag and `#CognifyzTechnologies` `#Cognifyz` `#CognifyzTech` | [`docs/linkedin-post.md`](linkedin-post.md) | **MANUAL (Draft Ready)** |
| p. 3–4 | Professional demo video hosted on LinkedIn | [`docs/demonstration-script.md`](demonstration-script.md), [`docs/video-storyboard.md`](video-storyboard.md) | **MANUAL (Script Ready)** |
| p. 4 | Separate deliverable/report per level | [`level-1-report.md`](level-1-report.md), [`level-2-report.md`](level-2-report.md), [`level-3-report.md`](level-3-report.md) + independent runnable JARs | **PASS** |
| p. 4 | Official submission form (to be shared later) | [`final-submission-checklist.md`](final-submission-checklist.md) | **PENDING** |
| p. 5 | Complete ≥ 4 of 6 tasks | All 6 of 6 completed and verified | **PASS (6 / 6)** |

## Task-Level Step Mapping

### Level 1 — Task 01: Basic Text-Based Game (PDF p. 6)

| Step | Module | Source File(s) | Test(s) | Evidence | Status |
|---|---|---|---|---|---|
| 1. Choose game type | `task-01-number-game` | `GuessingGame.java` (primary), `QuizSession.java` (bonus) | `GuessingGameTest`, `QuizSessionTest` | `evidence/level-1/task-01-demo.txt` | **PASS** |
| 2. Define rules & logic | `task-01-number-game` | `Difficulty.java`, `GuessingGame.java`, `QuizQuestionBank.java` | `correctGuessWinsAndComputesScore`, `quizBankContainsAtLeastTenQuestions` | `evidence/level-1/task-01-demo.txt` | **PASS** |
| 3. Conditional statements for flow | `task-01-number-game` | `GuessingGame.submitGuess()`, `QuizSession.getPerformanceGrade()`, `GameConsole.java` | `tooLowAndTooHighFeedbackWorkProperly`, `reachingMaxAttemptsEndsGameAsLoss`, `outOfRangeGuessDoesNotConsumeAttempt` | `evidence/level-1/task-01-demo.txt` | **PASS** |
| 4. Test & debug | `task-01-number-game` | `GameConsoleTest`, `GameReplayAndBoundsTest`, `GuessingGameTest`, `QuizSessionTest` | 16/16 passing | `evidence/test-reports/task-01-number-game-jacoco.csv` | **PASS** |

### Level 1 — Task 02: Number Patterns (PDF p. 7)

| Step | Module | Source File(s) | Test(s) | Evidence | Status |
|---|---|---|---|---|---|
| 1. Select pattern type | `task-02-pattern-generator` | `PatternType.java` (7 patterns) | `PatternGeneratorTest` | `evidence/level-1/task-02-demo.txt` | **PASS** |
| 2. Develop generator program | `task-02-pattern-generator` | `PatternGenerator.java`, `PatternConsole.java` | All 7 exact-string tests | `evidence/level-1/task-02-demo.txt` | **PASS** |
| 3. Use loops for structure | `task-02-pattern-generator` | Nested `for` loops & `while` prompt loops | `generatesDistinctDynamicOutputsAcrossMultipleDimensions` | `evidence/level-1/task-02-demo.txt` | **PASS** |
| 4. Verify correctness | `task-02-pattern-generator` | `PatternGeneratorTest`, `PatternMultiDimensionTest`, `PatternConsoleTest` | 14/14 passing (100% `PatternGenerator` line coverage) | `evidence/test-reports/task-02-pattern-generator-jacoco.csv` | **PASS** |

### Level 2 — Task 03: In-Memory CRUD Task Manager (PDF p. 8)

| Step | Module | Source File(s) | Test(s) | Evidence | Status |
|---|---|---|---|---|---|
| 1. Define `Task` class | `task-manager-core` | `model/Task.java` (with `updatedAt`) | `TaskServiceTest` | `evidence/level-2/task-03-demo.txt` | **PASS** |
| 2. Create task | `task-manager-core`, `task-03-crud-manager` | `InMemoryTaskRepository.add()`, `TaskService.createTask()` | `validatesTitleBoundsAndNeverReusesDeletedIds` | `evidence/level-2/task-03-demo.txt` | **PASS** |
| 3. Read & display tasks | `task-manager-core` | `listTasks()`, `getTaskById()`, `searchByTitle()`, `filterByStatus()` | `missingIdSearchFilterAndSortingWorkProperly` | `evidence/level-2/task-03-demo.txt` | **PASS** |
| 4. Update task details | `task-manager-core` | `TaskService.updateTask()`, `TaskUpdateRequest` | `crudOperationsTrackUpdatedTimestampAndPreserveUntouchedFields` | `evidence/level-2/task-03-demo.txt` | **PASS** |
| 5. Delete tasks | `task-manager-core` | `InMemoryTaskRepository.deleteById()`, `handleDelete()` | `fullCrudConsoleFlowAndEofWorkCleanly` | `evidence/level-2/task-03-demo.txt` | **PASS** |
| 6. Test scenarios | `task-manager-core`, `task-03-crud-manager` | `TaskServiceTest`, `TaskManagerConsoleTest`, `CrudManagerSmokeTest` | 7/7 passing | `evidence/test-reports/task-manager-core-jacoco.csv` | **PASS** |

### Level 2 — Task 04: Temperature Converter (PDF p. 9)

| Step | Module | Source File(s) | Test(s) | Evidence | Status |
|---|---|---|---|---|---|
| 1. Accept input | `task-04-temperature-converter` | `TemperatureConsole.promptTemperature()`, `parseFiniteDecimal()` | `TemperatureConsoleTest` | `evidence/level-2/task-04-demo.txt` | **PASS** |
| 2. Conversion logic | `task-04-temperature-converter` | `TemperatureConverter.java` (`BigDecimal`, `DECIMAL64`, `HALF_UP`) | `referencePoints*`, `decimalAndNegativeTemperaturesRoundWithHalfUpPolicy` | `evidence/level-2/task-04-demo.txt` | **PASS** |
| 3. Choose direction | `task-04-temperature-converter` | `ConversionDirection.java`, menu options 1–2 | `handlesBadInputsRecordsHistoryClearsAndExits` | `evidence/level-2/task-04-demo.txt` | **PASS** |
| 4. Test different values | `task-04-temperature-converter` | `TemperatureConverterTest`, `TemperatureConsoleTest` | 7/7 passing (100% `TemperatureConverter` coverage) | `evidence/test-reports/task-04-temperature-converter-jacoco.csv` | **PASS** |

### Level 3 — Task 05: Persistent CRUD with File I/O (PDF p. 10)

| Step | Module | Source File(s) | Test(s) | Evidence | Status |
|---|---|---|---|---|---|
| 1. Read/write text file (JSON) | `task-05-persistent-manager` | `JsonFileTaskRepository.java` (Jackson `2.23.1`, `data/tasks.json`) | `savesLoadsUpdatesDeletesAndPersistsAcrossRestarts` | `evidence/level-3/task-05-demo.txt`, `demo-tasks.json` | **PASS** |
| 2. File I/O error handling | `task-05-persistent-manager` | Temp-file atomic move, write-protection, `.bak` backup, rollback | `malformedJsonCreatesBackupProtectsFileAndBlocksOverwrite`, `skipsInvalidRecordsWhileKeepingValidTasksAndBackingUpOriginal`, `directoryPathFailsHonestlyWithoutFalseSuccess` | `evidence/test-reports/task-05-persistent-manager-jacoco.csv` | **PASS** |
| 3. Persistence testing | `task-05-persistent-manager` | `JsonFileTaskRepositoryTest`, `PersistentManagerSmokeTest` | 6/6 passing + 2-JVM live restart verified | `evidence/level-3/task-05-demo.txt` | **PASS** |

### Level 3 — Task 06: Interactive Web Scraper (PDF p. 11)

| Step | Module | Source File(s) | Test(s) | Evidence | Status |
|---|---|---|---|---|---|
| 1. Select site & target data | `task-06-web-scraper` | `BooksScraper`, `QuotesScraper`, `GenericPageScraper` | `ScraperSuiteTest.parsesBooksQuotesGenericAndMalformedHtml` | `evidence/level-3/task-06-live-demo.txt` | **PASS** |
| 2. Scraping library + safety | `task-06-web-scraper` | Jsoup `1.24.1`, `JsoupHttpFetcher`, `SafeHttpClient`, `SsrfGuard`, `RobotsTxtChecker` | `SsrfGuardTest`, `SafeHttpClientTest`, `ScraperSuiteTest` | `evidence/level-3/task-06-live-demo.txt` | **PASS** |
| 3. User-friendly output | `task-06-web-scraper` | `TableFormatter`, `CsvExporter`, Jackson `JsonExporter`, `ExportPathValidator` | `csvAndJacksonJsonExportsHandleSpecialCharsAndBlockPathTraversal` | `evidence/level-3/scraper-exports/*` | **PASS** |
| 4. Test different websites | `task-06-web-scraper` | Offline HTML fixtures + live `books.toscrape.com` & `quotes.toscrape.com` | 12/12 passing + live runs verified | `evidence/level-3/task-06-live-demo.txt` | **PASS** |
