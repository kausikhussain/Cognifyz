# Testing Strategy & Quality Gates

## Quality Gates Enforced by `./mvnw -B clean verify`

1. **Compiler (`maven-compiler-plugin:3.16.0`):** Targets Java 17 bytecode (`--release 17`) across all 8 modules.
2. **Automated Testing (`maven-surefire-plugin:3.7.0` + JUnit `5.14.5`):** **63 tests** executed completely offline (no live internet required).
3. **Static Style Check (`maven-checkstyle-plugin:3.6.0` + Checkstyle `10.26.1`):** Enforces [checkstyle.xml](../checkstyle.xml) across both `src/main/java` and `src/test/java` — **0 violations**. (Checkstyle 10.x is pinned deliberately because Checkstyle 14.x requires JDK 21+.)
4. **Code Coverage (`jacoco-maven-plugin:0.8.16`):** Generates CSV and HTML coverage reports in `modules/*/target/site/jacoco/`. Trivial entry points (`**/*App.class`), styling helpers (`**/ConsoleStyle.class`), and the launcher menu (`**/LauncherConsole.class`) are excluded in `pom.xml`. Console UI classes (`GameConsole`, `PatternConsole`, `TaskManagerConsole`, `TemperatureConsole`, `ScraperConsole`) are **kept visible** for transparent reporting.

## Testing Layers

| Layer | Examples | Isolation Mechanism |
|---|---|---|
| Business Logic Unit Tests | `GuessingGameTest`, `QuizSessionTest`, `PatternGeneratorTest`, `TemperatureConverterTest`, `TaskServiceTest` | Pure functions, injected `Random`, injected mutable `Clock` |
| Repository & Persistence Integration Tests | `JsonFileTaskRepositoryTest`, `PersistentManagerSmokeTest` | JUnit `@TempDir` isolated directories |
| Parser & Export Tests | `ScraperSuiteTest` (`BooksScraper`, `QuotesScraper`, `GenericPageScraper`, `CsvExporter`, `JsonExporter`, `ExportPathValidator`) | Local HTML fixtures in `src/test/resources/fixtures/` |
| Security & HTTP Resilience Tests | `SsrfGuardTest`, `SafeHttpClientTest` | Injectable `HostResolver` & mock single-hop `HttpFetcher` |
| Interactive Console Smoke Tests | `GameConsoleTest`, `PatternConsoleTest`, `TaskManagerConsoleTest`, `CrudManagerSmokeTest`, `TemperatureConsoleTest`, `LauncherConsoleTest` | Scripted `Scanner` + `ByteArrayOutputStream` |

## Defect Found & Fixed During Testing

- **`InMemoryTaskRepository` & `JsonFileTaskRepository` ID consumption bug:** `TaskServiceTest.validatesTitleBoundsAndNeverReusesDeletedIds` caught that `nextId++` ran *before* `new Task(...)` validated title/description length, causing rejected creations to skip IDs. Fixed both repositories to validate before incrementing `nextId`.
- **Jackson auto-closing writer:** `JsonFileTaskRepositoryTest` caught that Jackson's `writeValue(writer, ...)` closed `BufferedWriter` before our explicit `writer.flush()`, throwing `Stream closed`. Fixed by disabling `JsonGenerator.Feature.AUTO_CLOSE_TARGET` so `try-with-resources` owns closing.
