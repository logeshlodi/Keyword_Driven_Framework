# Enterprise perspective

## Keyword-driven testing in general

**Why enterprises use it.** Business analysts and manual testers can write and review tests in
a spreadsheet; automation engineers maintain a small, well-tested keyword library. Large
regression packs (banking, insurance, ERP, payments) often started this way, and tools such
as Robot Framework, Katalon and UFT/Tricentis are built on the same idea.

**When not to use it.** Small teams where everyone codes; products that change their UI
weekly (the sheets go stale faster than code would); complex logic with loops and branches,
which spreadsheets express badly; teams that want tests reviewed in pull requests (binary
`.xlsx` diffs are unreadable).

| | |
|---|---|
| Advantages | Readable by non-programmers; one keyword fixes many tests; data and steps change without a build; natural fit for manual test cases being automated. |
| Disadvantages | Excel is binary (merge conflicts, no diff review); weak typing (a typo is found only at run time unless checked, which is why `WorkbookTest` exists); logic and reuse are awkward; debugging needs row numbers in every message. |
| Scalability | Split workbooks by feature, keep one TestCases index, run cases in parallel (one browser each), and move steps to CSV, YAML or a database when the team grows. |
| Maintainability | Keep keywords generic (`click`, `verifyText`) and few; add business keywords (`login`) only for flows used everywhere; keep locators in one place (a locator sheet or page objects) in larger suites. |
| Performance | Reflection cost is negligible next to browser time; build the registry once; read each workbook once per run in large suites (cache) instead of once per case. |
| Security | No real secrets in sheets (use `${env:NAME}` and CI secrets); treat workbooks from others as untrusted input (POI parses them; keep POI current); the practice server binds to loopback only. |

## Module by module

### ExcelUtilities (Apache POI)
- Why: Excel is what testers already use; POI is the standard Java library for it.
- When not: when tests must be reviewed in Git; prefer CSV or YAML then.
- Trade-off: `WorkbookFactory` + `DataFormatter` give what the user sees, at the cost of loading the whole workbook in memory (fine for thousands of rows; use POI's streaming reader for very large files).

### KeywordRegistry and Engine (reflection)
- Why: adding a keyword needs no engine change (Open/Closed principle).
- When not: if keywords are few and fixed, a `Map<String, Consumer<TestStep>>` of lambdas is simpler and checked at compile time.
- Risk: reflection hides call sites from the IDE; `WorkbookTest` makes up for it by checking every sheet keyword at build time.

### ActionKeywords
- Why one instance per case: isolation and safe parallel runs.
- Watch out: a keyword library that grows to hundreds of methods becomes the new monolith; split it by area and register several classes in larger frameworks.

### BrowserFactory and FrameworkConfig
- Why: one code base for laptop, CI and Grid; headless in pipelines; no driver binaries to manage (Selenium Manager).
- Security: a Grid URL can carry credentials (cloud providers); pass it as an environment variable or CI secret, never in `kdf.properties`.

### TestCaseRunner and evidence
- Why: a failure must be understood from the CI artifacts alone: row number, expected and actual values, screenshot, page source.
- Cost: screenshots take space; keep them for failures (and explicit `takeScreenshot` steps) only.

### Practice site and live suite
- Why: pull requests should fail only for our changes. The public demos run weekly, on demand and on pull requests that touch the sheets or keywords (not a required check), as a health check of the real-world sheets. Every local case has a live twin, so a lesson that only works on our own page is noticed.

## Hybrid frameworks

Most enterprise frameworks end up hybrid: keyword-driven sheets for flows, Page Objects for
locators and page logic, data-driven rows for inputs, and sometimes BDD (Gherkin) on top for
business readability. The step from this repository is to let keywords call page-object methods
(`login`, `searchDirectory`) instead of raw locators, so locators live in code that reviewers
can diff.
