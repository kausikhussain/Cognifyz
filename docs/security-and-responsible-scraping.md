# Security & Responsible Scraping Guide

## Task 06 — Web Scraping Safeguards

| Control | Implementation | Purpose |
|---|---|---|
| Scheme & credential restriction | `UrlValidator.validateHttpUrl()` | Allows `http://` and `https://` only; rejects `file://`, `ftp://`, blank URLs, and embedded credentials (`user:pass@host`) |
| SSRF hostname blocking | `SsrfGuard.isBlockedHostname()` | Rejects `localhost`, `*.localhost`, `*.local`, `*.internal` before DNS lookup |
| SSRF IP filtering | `SsrfGuard.isBlockedAddress()` | Resolves all IPs via `HostResolver` and blocks loopback (`127/8`, `::1`), unspecified (`0.0.0.0`, `::`), RFC 1918 private (`10/8`, `172.16/12`, `192.168/16`), link-local / cloud metadata (`169.254/16`, `fe80::/10`), CGNAT (`100.64/10`), multicast, IPv6 ULA (`fc00::/7`), and IPv4-mapped IPv6 (`::ffff:x.x.x.x`) |
| Pre-robots SSRF validation | `WebScraperService.fetchHtmlPage()` | Blocks internal hosts **before** probing `/robots.txt` |
| Safe manual redirects | `JsoupHttpFetcher` (`followRedirects(false)`) + `SafeHttpClient` | Limits redirects to 5 hops, rejects loops, re-validates every `Location` target against `UrlValidator` and `SsrfGuard` |
| Resource limits | `JsoupHttpFetcher` & `SafeHttpClient` | 10 s timeout, 2 MB UTF-8 response size cap, HTTP 2xx check, HTML `Content-Type` check |
| Polite scraping etiquette | `RobotsTxtChecker`, `JsoupHttpFetcher.USER_AGENT`, `WebScraperService` | Checks `/robots.txt`, caches per origin, sends descriptive User-Agent, waits 1 s between paginated requests, requires user permission confirmation for custom URLs |
| Export path safety | `ExportPathValidator` | Rejects `..`, `/`, `\`, and `:` so exports stay confined to `outputDir` |
| Spreadsheet formula defense | `CsvExporter.neutralizeFormula()` | Prefixes leading `=`, `+`, `-`, `@`, `\t`, and `\r` with `'` before RFC 4180 quoting |

### Explicit Non-Goals & Limitations

- Does **not** bypass authentication, paywalls, CAPTCHAs, or anti-bot restrictions.
- Does **not** recursively crawl whole sites or collect personal data.
- Parses **static server-delivered HTML only**; client-side JavaScript SPAs are intentionally unsupported.
- `SsrfGuard` validates DNS at request time (note: full DNS-rebinding immunity requires pinning the resolved IP at the socket layer, which is out of scope for plain Jsoup connections).

## Task 05 — Data Integrity & File Safety

- Atomic-style temp-file write + move (`ATOMIC_MOVE` with `REPLACE_EXISTING` fallback) prevents partial/truncated `data/tasks.json`.
- Malformed JSON triggers backup creation and enables **write-protection** so existing user data is never silently overwritten.
- Failed writes roll back in-memory repository state and surface honest errors.
- All filesystem tests isolate data inside JUnit `@TempDir`.

## Repository Hygiene

- No secrets, API keys, or credentials exist in the codebase (`.gitignore` excludes `.env`, `*.local`, `*.pem`, `*.key`, runtime data, and build artifacts).
