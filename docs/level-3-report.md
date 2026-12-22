# Level 3 Report — Advanced (Task 05 & Task 06)

## 1. Introduction
Level 3 demonstrates production-minded engineering concerns: fault-tolerant JSON persistence via Jackson and responsible, SSRF-hardened web scraping via Jsoup.

## 2. Official Objectives (`SOFTWARE DEVELOPMENT.pdf`)
- **Task 05 (p. 10):** Enhance the CRUD application to store task data persistently using file I/O with error handling and persistence testing.
- **Task 06 (p. 11):** Fetch data from websites and present it in a user-friendly way using a web-scraping library.

## 3. Technical Approach & Implementation Details

### Task 05 — `modules/task-05-persistent-manager`
- Reuses `task-manager-core` directly by implementing `TaskRepository` with `JsonFileTaskRepository` (Jackson `2.23.1`, `jackson-datatype-jsr310`, schema version 1, `data/tasks.json`).
- **Safe writes:** Writes formatted JSON to a sibling temporary file, flushes and closes it (`AUTO_CLOSE_TARGET` disabled so `try-with-resources` owns closing), then moves it over `data/tasks.json` using `ATOMIC_MOVE` with `REPLACE_EXISTING` fallback.
- **Rollback & corruption safety:** Failed writes roll back in-memory state and throw `StorageException`. Malformed JSON creates a timestamped `.corrupt.<timestamp>.bak` backup and enables **write-protection** so existing data is never silently overwritten. Invalid/duplicate records are skipped with warnings and backed up.
- **Defect caught & fixed:** Integration testing caught Jackson auto-closing `BufferedWriter` before explicit `writer.flush()`.

### Task 06 — `modules/task-06-web-scraper`
- Uses **Jsoup `1.24.1`** and **Jackson `2.23.1`** (for RFC 8259 JSON export).
- **Modes:** `books.toscrape.com` preset (title, price, rating 1–5, availability, URL, pagination), `quotes.toscrape.com` preset (quote, author, tags, pagination), generic URL mode (overview, title, headings, paragraphs, links), and custom CSS selector/attribute mode.
- **Security controls:** `UrlValidator` (`http`/`https` only, no embedded creds), `SsrfGuard` (hostname + DNS IP checks covering loopback, private RFC 1918, link-local/metadata, CGNAT, multicast, IPv6 ULA, IPv4-mapped IPv6 — checked **before** probing `/robots.txt`), `SafeHttpClient` (manual redirect loop up to 5 hops with per-hop SSRF validation, loop detection, 2 MB body limit), 10 s timeout, polite 1 s delay, permission confirmation prompt, `ExportPathValidator` (blocks `..`, `/`, `\`, `:`), and `CsvExporter` (RFC 4180 + formula-injection prefix `'`).

## 4. Testing, Coverage & Evidence
- **Task 05:** 6 / 6 offline JUnit 5 tests passing (`JsonFileTaskRepository`: **81.7%**, module total: **81.1%** line coverage). Live 2-JVM run verified schema v1, `updatedAt` change, deletion of `#3`, and new ID `4` (`nextId: 5`) in [`evidence/level-3/demo-tasks.json`](../evidence/level-3/demo-tasks.json).
- **Task 06:** 12 / 12 offline JUnit 5 tests passing (`QuotesScraper`, `CsvExporter`, `JsonExporter`: **100%**, `SafeHttpClient`: **96.2%**, `ExportPathValidator`: **92.3%**, `TableFormatter`: **87.0%**, `BooksScraper`: **86.9%**, `RobotsTxtPolicy`: **80.6%**, `SsrfGuard`: **78.5%**). Live run verified `books.toscrape.com` (20 rows, 1 page), `quotes.toscrape.com` (20 rows, 2 pages), immediate bad-URL rejection, `../evil.csv` traversal rejection, and live SSRF blocking of `http://127.0.0.1:8080/admin`.
- **Exports & logs:** [`evidence/level-3/task-05-demo.txt`](../evidence/level-3/task-05-demo.txt), [`evidence/level-3/task-06-live-demo.txt`](../evidence/level-3/task-06-live-demo.txt), and `evidence/level-3/scraper-exports/`.

## 5. Limitations & Conclusion
Jsoup parses static server-rendered HTML only (no JS execution). `robots.txt` covers prefix `Allow`/`Disallow` without path globs or `Crawl-delay`. Task 05 is single-process without OS file locking. Both Level 3 modules pass all tests, Checkstyle, and live demonstrations.
