# Final Submission Checklist & Internal Self-Assessment

## Release Gate Checklist

- [x] All 6 tasks implemented across Levels 1, 2, and 3
- [x] Unified Maven multi-module architecture (`modules/*`) with shared `task-manager-core`
- [x] Optional unified console launcher (`developer-lab-launcher`) verified live
- [x] Every task independently runnable via `java -jar`
- [x] Task 03 strictly uses in-memory `ArrayList` storage
- [x] Task 05 demonstrably persists JSON across JVM restarts via Jackson `2.23.1`
- [x] Task 06 verified live on `books.toscrape.com` and `quotes.toscrape.com` with valid CSV & JSON exports
- [x] SSRF protection, manual redirect validation, body-size cap, timeout, `robots.txt`, and export path-traversal checks implemented & tested
- [x] Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`), Checkstyle (`10.26.1`), JaCoCo (`0.8.16`), and GitHub Actions CI (`ci.yml`) configured
- [x] `./mvnw.cmd -B clean verify` passes (`BUILD SUCCESS`, 0 Checkstyle violations, 63/63 tests passed, 90.1% core line coverage)
- [x] Root README, 8 module READMEs, 3 standalone level reports, technical report, architecture diagrams, testing strategy, security guide, requirements traceability, viva notes, demo script, storyboard, LinkedIn draft, and screenshot checklist complete
- [x] No fabricated screenshots, metrics, results, or unverified claims

## Internal Quality Self-Assessment Rubric *(Not an official Cognifyz rubric)*

| Area | Weight | Evidence | Test / Verification | Actual Result | Remaining Weakness | Corrective Action |
|---|---:|---|---|---|---|---|
| Official requirement coverage | 25 | `docs/requirements-traceability.md` | PDF slide audit (pp. 1–12) | All 6/6 tasks & steps PASS | Submission form pending; video/LinkedIn manual | Complete manual items below |
| Functional correctness | 20 | `evidence/level-1..3/*`, `launcher-demo.txt` | 63 JUnit tests + 7 live JAR runs | All PASS (caught & fixed ID-skip + Jackson close bugs) | Minor Shade overlap warnings on launcher uber-JAR | Optional: attach `-all` classifier on child JARs |
| Architecture & code quality | 15 | `docs/architecture.md`, `checkstyle.xml` | Checkstyle 10.26.1 across main+test | 0 violations; shared `task-manager-core` reused by Task 03 & 05 | `JsoupHttpFetcher` thin network wrapper untested offline | Add local JDK `HttpServer` integration test if desired |
| Automated testing & verification | 15 | `docs/test-report.md`, `evidence/test-reports/*` | `./mvnw.cmd -B clean verify` + JaCoCo | 63/63 pass; 90.1% core / 76.5% overall line coverage | GitHub Actions workflow not yet executed on GitHub remote | Run CI after pushing repo to GitHub |
| Validation, reliability & security | 10 | `docs/security-and-responsible-scraping.md` | `SsrfGuardTest`, `SafeHttpClientTest`, `JsonFileTaskRepositoryTest`, live `127.0.0.1` & `../evil.csv` tests | All blocked/recovered honestly | DNS rebinding requires socket-level pinning; `robots.txt` lacks globs | Documented explicitly |
| Documentation & reproducibility | 10 | `README.md`, 3 level reports, `mvnw` | Exact commands verified locally | Complete, consistent, no stale duplicates | Screenshots not yet captured | Intern to capture real screenshots |
| Presentation & evidence | 5 | `evidence/level-1..3/*`, `demonstration-script.md` | Real CLI transcripts & CSV/JSON files | Transcripts & exports ready | Real PNG screenshots & MP4 video pending | Follow manual capture checklists |

## Manual Actions Required Before Official Submission

- [ ] Replace `[Intern Name]` in [`LICENSE`](../LICENSE) and personalize reflections in [`learning-outcomes.md`](learning-outcomes.md).
- [ ] Capture actual PNG screenshots listed in [`evidence/screenshots/README.md`](../evidence/screenshots/README.md).
- [ ] Initialize Git & push to GitHub (if desired), verify `.github/workflows/ci.yml` turns green on GitHub Actions, and paste the repo URL into [`linkedin-post.md`](linkedin-post.md).
- [ ] Record the 4.5–5.5 min video following [`demonstration-script.md`](demonstration-script.md) and [`video-storyboard.md`](video-storyboard.md).
- [ ] Publish the reviewed LinkedIn post with video, tagging `@cognifyz-Technologies` and including `#CognifyzTechnologies #Cognifyz #CognifyzTech`.
- [ ] Complete the official Cognifyz submission form once released.
