# Task 06 — Interactive Web Scraper (Jsoup + SSRF Protection)

- **Level:** Level 3 — Advanced
- **Official Objective:** Fetch data from a website and present it in a user-friendly way using a Java web-scraping library (`org.jsoup:jsoup:1.24.1`).
- **Entry Point:** `com.cognifyz.lab.task06.WebScraperApp`

## Capabilities

1. **Books preset (`https://books.toscrape.com/`):** Full title, price, rating (1–5), availability, resolved URL, pagination (`1–10` pages).
2. **Quotes preset (`https://quotes.toscrape.com/`):** Quote text, author, tags, pagination (`1–10` pages).
3. **Custom public URL mode:** Overview, page title, headings (`h1–h6`), paragraphs, or links (`a[href]`).
4. **Custom CSS selector mode:** Element text or HTML attribute extraction (resolves `href`/`src`).
5. **Analysis & export:** Aligned ASCII table, keyword search, numeric-aware sorting, session history, RFC 4180 CSV (with spreadsheet formula neutralization), and Jackson RFC 8259 JSON export.

## Security & Responsible Scraping Controls

- Allows `http://` and `https://` only; rejects embedded URL credentials (`user:pass@host`).
- **`SsrfGuard`:** Rejects `localhost`, `*.localhost`, `*.local`, `*.internal`; resolves all IPs and blocks loopback (`127/8`, `::1`), unspecified (`0.0.0.0`, `::`), RFC 1918 private (`10/8`, `172.16/12`, `192.168/16`), link-local / cloud metadata (`169.254/16`, `fe80::/10`), CGNAT (`100.64/10`), multicast, IPv6 ULA (`fc00::/7`), and IPv4-mapped IPv6 (`::ffff:x.x.x.x`). Checks SSRF **before** probing `/robots.txt`.
- **Safe manual redirects:** Disables automatic redirects in Jsoup; `SafeHttpClient` follows up to 5 hops manually, re-validating every `Location` destination against `UrlValidator` and `SsrfGuard` and blocking loops.
- **Resource & policy limits:** 10 s timeout, 2 MB body cap, HTTP 2xx + HTML `Content-Type` verification, `/robots.txt` check with per-origin cache, descriptive User-Agent, 1 s polite delay between pages, explicit permission prompt for custom URLs, and `ExportPathValidator` blocking path traversal (`..`, `/`, `\`).

## Build & Run

```bash
./mvnw -pl modules/task-06-web-scraper -am verify
(cd modules/task-06-web-scraper && java -jar target/task-06-web-scraper-1.0.0.jar)
```

Optional flags: `--output-dir <path>`, `--delay-ms <ms>`, `--no-color`, `--color`.

## Known Limitations

- Jsoup parses server-delivered static HTML only; client-side JavaScript SPAs, authenticated portals, and CAPTCHA/anti-bot-protected pages are intentionally unsupported.
- `robots.txt` evaluation supports `User-agent`, `Allow`, and `Disallow` prefix matching (wildcard path globs and `Crawl-delay` are not implemented).

## Learning Outcomes

HTML DOM scraping, SSRF mitigation, safe redirect validation, `robots.txt` compliance, formula-safe CSV export, Jackson JSON export, offline fixture testing.
