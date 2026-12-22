# Viva & Interview Preparation Notes

Plain-English walkthroughs plus **5 interview Q&As** for each of the 6 tasks in **Cognifyz Developer Lab**.

---

## Task 01 — Number Guessing Game (+ Bonus Quiz) (`modules/task-01-number-game`)

**How it works:** Separates `GuessingGame` and `QuizSession` rules from `GameConsole` I/O. Injects `Random` so unit tests fix seeds and verify exact outcomes, bounds, and shuffling.

1. **Q: Why inject `Random` instead of calling `Math.random()`?**
   **A:** Injecting `Random` lets tests pass a fixed seed (`new Random(42L)`) for reproducible secret numbers and quiz shuffle orders.
2. **Q: Why don't out-of-range guesses consume attempts?**
   **A:** Bounds checking happens before incrementing `attemptsUsed`, so typos never penalize the player.
3. **Q: How do you handle `Ctrl+D` / `Ctrl+Z` cleanly?**
   **A:** Checking `scanner.hasNextLine()` before reading prevents `NoSuchElementException` and triggers a clean menu exit.
4. **Q: Why give 9 attempts for `1–500` on Hard?**
   **A:** Binary search solves $N$ items in at most $\lceil \log_2 N \rceil$ guesses, and $\lceil \log_2 500 \rceil = 9$ ($2^9 = 512$).
5. **Q: Why expose `launch(Scanner, PrintStream, String[])` alongside `main()`?**
   **A:** So `developer-lab-launcher` can launch Task 01 using caller-owned streams and return to the main menu without closing `System.in`.

---

## Task 02 — Number Pattern Generator (`modules/task-02-pattern-generator`)

**How it works:** `PatternGenerator` implements 7 dynamic nested-loop patterns returning `\n`-delimited `String`s without trailing spaces.

1. **Q: Why return `String` instead of calling `System.out.println` inside loops?**
   **A:** Pure functions returning strings allow direct `assertEquals(expected, actual)` JUnit assertions without stdout capture.
2. **Q: How do centered pyramids stay aligned for 2- and 3-digit numbers?**
   **A:** `symmetricGap()` selects gap `1` for odd cell widths and `2` for even widths so `(cellWidth + gap) / 2` is always an exact integer half-stride.
3. **Q: Why cap Pascal's triangle at 13 rows and use `long`?**
   **A:** `long` prevents overflow, and row 13 (`C(12,6) = 924`) stays within 51 characters for 80-column terminals.
4. **Q: What is the time complexity of Floyd's and Pascal's triangles?**
   **A:** Both perform $n(n + 1)/2$ inner steps, which is $O(n^2)$.
5. **Q: How do tests prove patterns are dynamic and not hardcoded?**
   **A:** `PatternMultiDimensionTest` verifies outputs differ across sizes `2` and `3` with exact line counts, alongside exact checks for sizes `1`, `4`, `5`, and `maxRows`.

---

## Task 03 — In-Memory CRUD Task Manager (`task-manager-core` + `task-03-crud-manager`)

**How it works:** `TaskService` depends only on the `TaskRepository` interface; Task 03 injects `InMemoryTaskRepository` (`ArrayList`), keeping it 100% in-memory while sharing code cleanly with Task 05.

1. **Q: Why create a shared `task-manager-core` module?**
   **A:** Task 03 and Task 05 share domain validation, CRUD rules, sorting, filtering, and UI; only the storage repository differs.
2. **Q: What bug did your unit test catch in `InMemoryTaskRepository.add()`?**
   **A:** `nextId++` initially executed before `new Task(...)` validated title/description length, skipping IDs on rejected entries. Validating first fixed it in both repositories.
3. **Q: Why use `ResolverStyle.STRICT` with pattern `uuuu-MM-dd`?**
   **A:** Default `SMART` parsing silently turns `2026-02-30` into `2026-02-28`; `STRICT` rejects impossible dates properly.
4. **Q: Why return defensive copies from `findAll()` / `findById()`?**
   **A:** To prevent callers from mutating stored objects without going through `TaskService` validation and `updatedAt` tracking.
5. **Q: How do partial updates distinguish "keep" from "clear optional field"?**
   **A:** `TaskUpdateRequest` treats `null` as "keep existing" and uses explicit `clearDescription` / `clearDueDate` flags.

---

## Task 04 — Temperature Converter (`modules/task-04-temperature-converter`)

**How it works:** Pure `BigDecimal` math (`MathContext.DECIMAL64` internally, `HALF_UP` to 2 decimals on display) separated from `TemperatureConsole`.

1. **Q: Why use `BigDecimal` instead of `double`?**
   **A:** `BigDecimal` avoids binary floating-point representation drift (e.g., `-459.66999999999996`) and enforces an explicit rounding policy (`HALF_UP`).
2. **Q: Why check for `"NaN"` and `"Infinity"` strings before constructing `BigDecimal`?**
   **A:** Both are invalid temperatures, and checking explicitly yields a clear domain error message.
3. **Q: Why enforce `-273.15 °C` / `-459.67 °F`?**
   **A:** Those represent absolute zero (0 K); lower values are physically impossible.
4. **Q: How is `-0.00` prevented?**
   **A:** If `rounded.compareTo(BigDecimal.ZERO) == 0`, it is replaced with `BigDecimal.ZERO` at scale 2.
5. **Q: What does `100 °F` convert to under `HALF_UP` at scale 2?**
   **A:** `37.777777... °C`, which rounds to `37.78 °C`.

---

## Task 05 — Persistent JSON CRUD Task Manager (`modules/task-05-persistent-manager`)

**How it works:** Swaps `InMemoryTaskRepository` for Jackson `JsonFileTaskRepository` (`data/tasks.json`, schema version 1, `JavaTimeModule`), preserving `updatedAt` and `nextId` across JVM restarts.

1. **Q: Why write to a sibling temp file and move it into place?**
   **A:** To prevent truncated/corrupted `data/tasks.json` if writing fails midway; creating it in the same directory keeps it on the same filesystem for atomic rename.
2. **Q: Why did you disable `JsonGenerator.Feature.AUTO_CLOSE_TARGET`?**
   **A:** Jackson closes the `BufferedWriter` inside `writeValue()` by default, causing a subsequent `writer.flush()` to throw `Stream closed`. Disabling it lets `try-with-resources` own flushing and closing.
3. **Q: What happens when `data/tasks.json` contains malformed JSON?**
   **A:** It copies the untouched file to a timestamped `.corrupt.<timestamp>.bak` backup and sets `writeProtected = true` so subsequent writes cannot silently overwrite damaged data.
4. **Q: Why roll back in-memory state if `saveAtomically()` fails?**
   **A:** So memory and disk never disagree—otherwise the UI would falsely claim a task was saved when it disappears after restart.
5. **Q: How do you test file persistence without touching real user data?**
   **A:** Every storage and smoke test uses JUnit 5 `@TempDir` isolated temporary directories.

---

## Task 06 — Interactive Web Scraper (`modules/task-06-web-scraper`)

**How it works:** Jsoup `1.24.1` behind `HttpFetcher`, `SafeHttpClient`, `SsrfGuard`, and `RobotsTxtChecker`, exporting RFC 4180 formula-safe CSV and Jackson RFC 8259 JSON through `ExportPathValidator`.

1. **Q: What is SSRF and how does `SsrfGuard` mitigate it?**
   **A:** Server-Side Request Forgery tricks a fetcher into contacting internal services (like `127.0.0.1` or `169.254.169.254`). `SsrfGuard` blocks internal hostnames and resolves all IPs (unwrapping IPv4-mapped IPv6) to block loopback, private, link-local, CGNAT, multicast, and unique-local ranges before even probing `/robots.txt`.
2. **Q: Why disable automatic redirects in Jsoup?**
   **A:** Automatic redirects could bounce a public URL to `http://127.0.0.1/admin`. Disabling them lets `SafeHttpClient` validate every `Location` hop against `UrlValidator` and `SsrfGuard` (max 5 hops, loop check).
3. **Q: Why does `CsvExporter` prefix cells starting with `=`, `+`, `-`, `@` with `'`?**
   **A:** To neutralize spreadsheet formula injection when scraped content is opened in Excel or Google Sheets.
4. **Q: How does `ExportPathValidator` stop path traversal?**
   **A:** It rejects `..`, `/`, `\`, and `:`, and verifies the normalized target path starts with the configured `outputDir`.
5. **Q: What websites can this scraper NOT scrape?**
   **A:** Jsoup handles static server-rendered HTML only—JavaScript SPAs, login-walled pages, paywalls, and CAPTCHA/bot-protected sites are unsupported (and bypassing protections is prohibited).
