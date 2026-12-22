# Technical Report — Cognifyz Developer Lab

## 1. Executive Summary
**Cognifyz Developer Lab** (`cognifyz-developer-lab`) is an independently developed Java 17 Maven multi-module portfolio implementing **all 6 tasks across Levels 1, 2, and 3** of the Cognifyz Technologies Software Development Internship Program. It demonstrates a deliberate progression from core control flow to shared layered OOP architecture, Jackson JSON persistence, and SSRF-hardened Jsoup web scraping.

## 2. Technology Stack & Reproducibility

| Component | Version | Role |
|---|---|---|
| Java (`--release 17`) | Verified on JDK 23.0.1 | Records, switch expressions, `java.nio.file`, `BigDecimal` |
| Maven + Wrapper | 3.9.11 (`mvnw` / `mvnw.cmd`) | Reproducible multi-module build without manual Maven install |
| JUnit 5 (`junit-bom`) | 5.14.5 | Automated offline unit & integration tests |
| Jackson (`jackson-bom`) | 2.23.1 | Task 05 JSON persistence (`jsr310`) & Task 06 JSON export |
| Jsoup | 1.24.1 | Task 06 HTML DOM parsing and HTTP retrieval |
| JaCoCo | 0.8.16 | Line & branch code coverage reports |
| Checkstyle (via plugin `3.6.0`) | 10.26.1 | Enforced code style across main & test sources (JDK 17 compatible) |
| GitHub Actions | `ci.yml` | Clean CI build on Temurin JDK 17 |

No application frameworks (Spring Boot, databases, Docker) are used.

## 3. Architecture Highlights
- **8 cohesive modules** under `modules/`: 6 runnable tasks, `task-manager-core` (shared by Task 03 & Task 05 via `TaskRepository`), and `developer-lab-launcher` (optional unified menu).
- **Standalone execution:** Every task JAR runs independently via `java -jar`. Tasks 03, 05, 06, and the launcher are shaded uber-JARs.
- **No `System.in` lock-in:** Each app exposes `launch(Scanner, PrintStream, String[])` alongside `main(String[])` so the unified launcher cleanly returns to its menu when a task exits.

## 4. Verification Summary
- **`./mvnw.cmd -B clean verify`:** `BUILD SUCCESS` across all 9 reactor projects (~30 s).
- **Checkstyle:** **0 violations** across all main and test files.
- **Automated JUnit 5 tests:** **63 executed, 63 passed, 0 failures, 0 errors, 0 skipped** (all offline).
- **JaCoCo coverage:** **90.1% line coverage (`988 / 1,097`)** across core business-logic classes; **76.5% (`1,894 / 2,477`)** across all measured classes including console UIs and network-only `JsoupHttpFetcher`.
- **Live runs:** All 6 standalone JARs + unified launcher JAR executed cleanly; Task 05 verified across 2 separate JVM restarts; Task 06 verified live against both `books.toscrape.com` and `quotes.toscrape.com`, plus live SSRF (`127.0.0.1`) and path-traversal (`../evil.csv`) rejection.

## 5. Known Technical Warnings & Limitations
1. **Shade overlap warnings on `developer-lab-launcher`:** Because `task-03`, `task-05`, and `task-06` replace their primary artifact with shaded JARs, shading them into `developer-lab-launcher` emits benign Maven Shade overlap warnings for shared `jackson`/`task-manager-core` classes (identical versions). Runtime verification passed cleanly.
2. **Task 06 static HTML only:** No JavaScript execution; `robots.txt` excludes path globs and `Crawl-delay`.
3. **Task 05 single-process storage:** No cross-process file lock.
4. **In-memory state in Tasks 01–04:** Resets on exit by design.

See [`level-1-report.md`](level-1-report.md), [`level-2-report.md`](level-2-report.md), [`level-3-report.md`](level-3-report.md), [`security-and-responsible-scraping.md`](security-and-responsible-scraping.md), and [`test-report.md`](test-report.md) for deep dives.
