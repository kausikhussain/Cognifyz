# Demonstration Video Script (4:30 – 5:30 min)

> **Status:** Draft script ready to record — **no video has been recorded or uploaded yet.** Replace `[Your Name]` and adjust pacing naturally.

## Recording Prep
- Font size: 16–18 pt dark terminal theme, 1920×1080 capture, Do Not Disturb enabled.
- Pre-build before recording with `.\mvnw.cmd -B clean verify` so viewers don't wait for downloads.
- Never show secrets, personal files, or fabricated output.

---

## [0:00 – 0:30] 1. Project Introduction & Repository
- **Command / View:** Open `e:\Cognifyz` showing `modules/`, `docs/`, `evidence/`, `mvnw`, `checkstyle.xml`, `.github/workflows/ci.yml`, and root `README.md`.
- **Narration:**
  > "Hello everyone, I'm [Your Name]. This is **Cognifyz Developer Lab**, my independently built Java 17 portfolio for the **Cognifyz Technologies Software Development Internship**. Instead of stopping at the minimum four tasks, I built all six tasks across Levels 1, 2, and 3 inside a Maven multi-module architecture with a shared core library, Maven Wrapper, Checkstyle, JaCoCo coverage, and GitHub Actions CI."

## [0:30 – 1:15] 2. Tech Stack & Unified Launcher
- **Command:** `java -jar modules/developer-lab-launcher/target/developer-lab-launcher-1.0.0.jar`
- **Action:** Show the clean menu organizing Levels 1–3, mention that every module also runs standalone, then exit or launch Task 01 directly from the launcher.
- **Narration:**
  > "I kept the stack intentionally focused: Java 17, Maven Wrapper 3.9.11, JUnit 5, Jackson for JSON persistence, and Jsoup for HTML parsing—no heavy frameworks or databases. The optional launcher puts every task in one menu while keeping each module independently runnable."

## [1:15 – 2:05] 3. Level 1 Demonstrations (Task 01 & Task 02)
- **Task 01 (`1:15–1:42`):** Launch option `1`. Enter `oops` and `999` (show attempts stay untouched), play a quick Easy round, briefly open option `2` (12-question shuffled quiz), exit back to menu.
- **Task 02 (`1:42–2:05`):** Launch option `2`. Enter `20` (rejected), then render **Palindromic Pyramid (`rows=5`)** and **Pascal's Triangle (`rows=5`)**.
- **Narration:**
  > "In Level 1, **Task 01** implements a Number Guessing Game with three difficulties, hints, scoring, replay, and a bonus 12-question shuffled programming quiz—using injected randomness for deterministic tests. **Task 02** uses nested loops to generate seven aligned patterns dynamically, returning plain strings so every row and column is unit tested."

## [2:05 – 3:00] 4. Level 2 Demonstrations (Task 03 & Task 04)
- **Task 03 (`2:05–2:38`):** Launch option `3`. List empty table → create a task (reject blank title and `2026-02-30`!) → list table → update status to `In Progress` (point out `updatedAt`) → delete with confirmation.
- **Task 04 (`2:38–3:00`):** Launch option `4`. Enter `NaN` and `-300` (rejected) → convert `100 °C` → `212.00 °F` → convert `100 °F` → `37.78 °C` (`HALF_UP`) → show history.
- **Narration:**
  > "Level 2 introduces OOP architecture. **Task 03** runs on a shared `task-manager-core` module using an `ArrayList`-backed `InMemoryTaskRepository`, strict calendar date parsing, partial updates with `updatedAt` timestamps, search, filter, sort, and non-reused IDs. **Task 04** uses `BigDecimal` with `DECIMAL64` math and `HALF_UP` two-decimal rounding, rejecting `NaN`, `Infinity`, and anything below absolute zero."

## [3:00 – 4:15] 5. Level 3 Demonstrations (Task 05 & Task 06)
- **Task 05 (`3:00–3:38`):** Run `(cd modules/task-05-persistent-manager && java -jar target/task-05-persistent-manager-1.0.0.jar)`. Add two tasks, exit, open `data/tasks.json` side-by-side showing `schemaVersion: 1`, relaunch, confirm both loaded, update `#1` to `COMPLETED`, delete `#2`, add a third task (ID `3`), and flash the updated JSON.
- **Task 06 (`3:38–4:15`):** Run `(cd modules/task-06-web-scraper && java -jar target/task-06-web-scraper-1.0.0.jar)`. Scrape `books.toscrape.com` (1 page), sort by Price ascending, reject `../evil.csv` traversal, export `books.csv` and `books.json`. Scrape `quotes.toscrape.com` (2 pages). Test `http://127.0.0.1:8080/admin` (option `3`) to show live SSRF blocking!
- **Narration:**
  > "Level 3 reuses the exact same `TaskService` from `task-manager-core` inside **Task 05**, swapping in a Jackson `JsonFileTaskRepository`. It writes to a temp file before replacing `data/tasks.json`, rolls back memory on save errors, and write-protects + backs up malformed JSON so data is never silently lost. **Task 06** is an interactive Jsoup scraper supporting `books.toscrape.com`, `quotes.toscrape.com`, generic URLs, and CSS selectors—hardened with SSRF IP filtering, validated manual redirects, `robots.txt` checking, polite delays, traversal-safe paths, formula-safe CSV, and Jackson JSON exports."

## [4:15 – 4:50] 6. Testing, Checkstyle, Coverage & CI
- **View:** Flash `.\mvnw.cmd -B clean verify` summary, `docs/test-report.md`, and `.github/workflows/ci.yml`.
- **Narration:**
  > "One command—`mvnw clean verify`—runs 63 offline JUnit 5 tests with zero failures, enforces Checkstyle with zero violations, and generates JaCoCo coverage showing 90.1% line coverage across core business logic."

## [4:50 – 5:15] 7. Closing
- **View:** Root `README.md` end card with GitHub repo placeholder and hashtags.
- **Narration:**
  > "This project strengthened my Java fundamentals, clean modular architecture, data-integrity handling, and security mindset. Thank you to **Cognifyz Technologies** for this internship programme. Check out the repository link in the post below—thanks for watching!"
