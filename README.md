# project-keyword-driven-selenium

[![CI](https://github.com/logeshlodi/project-keyword-driven-selenium/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/project-keyword-driven-selenium/actions/workflows/ci.yml)
[![Live demo sites](https://github.com/logeshlodi/project-keyword-driven-selenium/actions/workflows/live.yml/badge.svg)](https://github.com/logeshlodi/project-keyword-driven-selenium/actions/workflows/live.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-green)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning project for the **keyword-driven** test automation pattern. Test steps live in an
Excel workbook; a small engine reads each row and calls the Java method named in its
*Action Keyword* column; Selenium WebDriver does the browser work.

It started in 2022 as a 5-class Eclipse project and was modernized in December 2026 to current
Java, Selenium and CI practice while keeping the original idea and class names.

## Learning objectives

After working through this repository you can explain and build:

1. What keyword-driven testing is, and how it differs from data-driven and BDD.
2. How to read test steps from Excel with Apache POI, safely and on every OS.
3. How an engine maps a keyword to a method with Java reflection (and why that beats if/else).
4. How to turn a sheet cell such as `css=button[type='submit']` into a Selenium locator.
5. Explicit waits, native and custom dropdowns, alerts, screenshots on failure.
   Since Dec 2026 also keywords for every common control: check boxes, multi-selects, confirm and
   prompt, frames, windows, hover, right- and double-click, drag and drop, keys, upload, waits,
   scrolling, shadow DOM, basic auth and cookies ([docs/controls.md](docs/controls.md)).
6. Configuration without code changes: browser, headless, Selenium Grid, tags.
7. Test isolation and parallel runs (one browser per test case).
8. CI on several browsers and operating systems, and a scheduled suite against a public demo.

## Technology stack

| Area | Choice |
|---|---|
| Language | Java 25 (LTS) |
| Build | Maven 3.10.3 through the Maven wrapper |
| Browser automation | Selenium 4.55.0 with Selenium Manager (no driver downloads by hand) |
| Excel | Apache POI 6.0.1 (`poi-ooxml`) |
| Tests and runners | JUnit 6.1.3, AssertJ 3.27.7 |
| Logging | SLF4J 2.0.20 (slf4j-simple); POI's Log4j API routed to SLF4J |
| Grid | Selenium Grid 4 in Docker (`docker-compose.yml`) |
| CI | GitHub Actions: Ubuntu and Windows; Chrome, Firefox, Edge; Grid; live run on public demo sites |

## Architecture

```mermaid
flowchart LR
    TC[TestCases sheet<br/>Run Y/N, tags] --> R[TestCaseRunner]
    S[Steps sheet<br/>PracticeHRM / OrangeHRM / DemoWebShop] --> X[ExcelUtils]
    X --> R
    R -->|"${baseUrl}, ${env:NAME}"| V[Variables]
    R --> E[Engine]
    E --> K[KeywordRegistry<br/>@Keyword methods]
    K --> A[ActionKeywords]
    A --> L[LocatorUtils]
    A --> B[BrowserFactory]
    B --> W[(Chrome / Firefox / Edge<br/>local or Selenium Grid)]
    C[FrameworkConfig<br/>-D, env, kdf.properties] --> R
    C --> B
```

One test case = one browser. `TestCaseRunner` reads the case's rows, replaces placeholders,
and hands them to `Engine`, which asks `KeywordRegistry` for the method behind each keyword
and calls it on a fresh `ActionKeywords`. On failure the runner saves a screenshot and the page
source. More in [docs/architecture.md](docs/architecture.md).

## Folder structure

```
.
├── .github/                    CI, live workflow, Dependabot, templates, CODEOWNERS
├── docs/                       Guide, interview prep, enterprise notes, validation report
├── docker-compose.yml          Selenium Grid (chrome, firefox, edge profiles)
├── mvnw, mvnw.cmd, .mvn/       Maven wrapper
├── pom.xml
└── src
    ├── main/java/io/github/logeshlodi/keyworddriven
    │   ├── actionkeywords/   ActionKeywords (the keyword library), @Keyword
    │   ├── config/           FrameworkConfig
    │   ├── constants/        Constants (columns, sheet names, locator types)
    │   ├── driver/           BrowserFactory, BrowserType
    │   ├── executionengine/  Engine, KeywordRegistry, TestCaseRunner, StepFailedException
    │   ├── practice/         PracticeSite (local web server)
    │   └── utils/            ExcelUtils, LocatorUtils, TestStep, TestCase, Variables
    ├── main/resources        kdf.properties, simplelogger.properties, practice-site/
    ├── test/java/io/github/logeshlodi/keyworddriven  Unit tests, WorkbookTest, suites/ (browser suites)
    └── test/resources        test-data-core.xlsx, junit-platform.properties
```

## Prerequisites

- Java 25 (for example [Eclipse Temurin](https://adoptium.net/)); `java -version` should say 25.
- A browser: Chrome, Firefox or Edge. Selenium Manager downloads the matching driver.
- Optional: Docker, for Selenium Grid. Excel or LibreOffice, to edit the workbook.

Maven itself is not needed: `./mvnw` downloads Maven 3.10.3 on first use.

## Running

All commands run from the `project-keyword-driven-selenium` folder. On Windows use `mvnw.cmd`.

| Goal | Command |
|---|---|
| Unit tests and workbook checks (no browser) | `./mvnw verify` |
| Every practice test case in Chrome | `./mvnw verify -Pui` |
| Headless, another browser | `./mvnw verify -Pui -Dkdf.headless=true -Dkdf.browser=firefox` |
| Only cases tagged smoke | `./mvnw verify -Pui -Dkdf.tags=smoke` |
| One case | `./mvnw verify -Pui -Dkdf.testCase=PRAC_03` |
| Two browsers at a time | `./mvnw verify -Pui,parallel -Dkdf.threads=2` |
| Every live case on the public demo sites (OrangeHRM 5, Demo Web Shop, the-internet, Selenium's test pages, jQuery UI, Test Pages, Expand Testing) | `./mvnw verify -Plive` |
| One live case | `./mvnw verify -Plive -Dkdf.testCase=LIVE_04` |
| Only the control cases (live) | `./mvnw verify -Plive -Dkdf.tags=controls` |
| Driver script with a summary (`Engine.main`) | `./mvnw compile exec:java -Dkdf.tags=practice` |
| One unit test class | `./mvnw test -Dtest=LocatorUtilsTest` |
| Practice site by hand | `./mvnw compile exec:java -Dexec.mainClass=io.github.logeshlodi.keyworddriven.practice.PracticeSite` then open http://127.0.0.1:8080/login.html (Admin / admin123) |

Selenium Grid in Docker:

```bash
docker compose --profile chrome up -d          # or firefox, edge
./mvnw verify -Pui -Dkdf.remoteUrl=http://localhost:4444 -Dkdf.headless=true
docker compose --profile chrome down
```

## Reports

- JUnit XML and text reports: `target/surefire-reports/` (one entry per test case, by name).
- HTML report: `./mvnw surefire-report:report-only` writes `target/reports/surefire.html`.
- Failure evidence: `target/evidence/<TestCaseID>.png` and `.html`; the `takeScreenshot` keyword
  writes there too. CI uploads both folders as build artifacts.

## Configuration

Every setting can come from a `-D` system property, an environment variable (upper case,
dots as underscores) or `src/main/resources/kdf.properties`, in that order.

| Key | Default | Meaning |
|---|---|---|
| `kdf.browser` | (sheet) | Overrides the `openBrowser` step: chrome, firefox, edge |
| `kdf.headless` | false | Run without a window |
| `kdf.timeoutSeconds` | 10 | Explicit wait timeout |
| `kdf.remoteUrl` | (local) | Selenium Grid or cloud URL |
| `kdf.workbook` | `src/test/resources/test-data-core.xlsx` | Workbook to run |
| `kdf.tags` | (all) | Comma-separated tags; a case runs if it has any |
| `kdf.testCase` | (all) | Comma-separated test case IDs |
| `kdf.evidenceDir` | `target/evidence` | Screenshots and page sources |
| `kdf.threads` | 3 | Browsers at a time with `-Pparallel` |

Secrets: write `${env:MY_PASSWORD}` in the Test Data column and set the environment variable
(a GitHub Actions secret in CI). Never commit a real password to the workbook. The demo
credentials `Admin` / `admin123` are public and used only for practice sites.

## The workbook

`src/test/resources/test-data-core.xlsx`:

| Sheet | Purpose |
|---|---|
| TestCases | Test Case ID, Description, Steps Sheet, Run (Y/N), Tags |
| PracticeHRM | Steps for the local Practice HRM site (offline; runs in CI on every PR) |
| OrangeHRM | Steps for the OrangeHRM 5 public demo: LIVE_01, LIVE_02, LIVE_03, LIVE_05 (live run) |
| DemoWebShop | Steps for Tricentis' Demo Web Shop: LIVE_04 (live run) |
| Controls | Steps for every common control on public practice sites: CTRL_01 to CTRL_16 (live run, tag `controls`, see [docs/controls.md](docs/controls.md)) |
| Keywords | Every keyword, what it needs and does; the Action Keyword dropdowns read from it |
| Legacy_v1 | The 2022 layout without a Locator column, kept to show how the framework grew |

### Local cases and their live twins

The PRAC cases run against the local Practice HRM site, so pull request checks never fail
because someone else's server is slow. Each one has a live twin that teaches the same keywords
on a real public page, so you can see the lesson work on the internet too (`-Plive`).
`WorkbookTest` fails if a practice case has no live twin (its Description says "live twin of
PRAC_nn").

| Local case (PracticeHRM) | Live twin | Live site | Keywords practised |
|---|---|---|---|
| PRAC_01 Log in with a valid user | LIVE_02 | [OrangeHRM 5 demo](https://opensource-demo.orangehrmlive.com/) | `verifyTitle`, `enterUserName`, `enterPassword`, `click`, `verifyText`, `waitForVisible` (dashboard widgets load after the page) |
| PRAC_02 Wrong password shows an error | LIVE_03 | OrangeHRM 5 demo | `verifyText` on the "Invalid credentials" message |
| PRAC_03 Search the directory by job title (native select) | LIVE_04 | [Demo Web Shop](https://demowebshop.tricentis.com/) advanced search | `clickLinks`, `enterText`, `selectByVisibleText` on a native `<select>`, XPath `verifyText` on the results. OrangeHRM 5 has no native select, and the shop shows no record count, so the twin checks result names instead |
| PRAC_04 Filter by location (custom dropdown) and reset (alert) | LIVE_05 | OrangeHRM 5 demo, then [the-internet](https://the-internet.herokuapp.com/javascript_alerts) | `selectFromCustomDropdown` (Location), Reset, `acceptAlert` (OrangeHRM has no JavaScript alerts), `takeScreenshot` |
| PRAC_05 switched off with Run = N | none | none | shows the Run column; runs nowhere on purpose |

LIVE_01 (log in and search the directory by job title) is the original OrangeHRM case and stays.

Steps sheet columns: Test Case ID, Test Case Name, Step Description, Locator (`type=value` or
`NA`), Action Keyword, Test Data. Locator types: `id`, `name`, `xpath`, `css`/`cssSelector`,
`class`/`className`, `link`/`linkText`, `partialLinkText`, `tag`/`tagName`.

Adding a test case: add a TestCases row, add its steps with the same ID to a steps sheet, run
`./mvnw verify` (WorkbookTest checks keywords and locators in seconds), then `-Pui`.

Adding a keyword: add a public method `void name(TestStep step)` with `@Keyword` to
`ActionKeywords`, add a row to the Keywords sheet (WorkbookTest fails until you do), and use it.

## Learning roadmap

[docs/learning-roadmap.md](docs/learning-roadmap.md) walks through the code in 12 steps, from
reading one Excel row to running on Selenium Grid in CI.

## Interview preparation

[docs/interview-prep/](docs/interview-prep/README.md): beginner, intermediate and advanced
questions with answers, real scenarios, common mistakes and trade-offs for each topic.
Start with [How to explain this repo in an interview](docs/interview-prep/00-how-to-explain-this-repo.md):
a two-minute answer, design choices, one problem solved and the follow-up questions to expect.

## More documentation

- [Keywords for every common control](docs/controls.md)
- [Architecture and design patterns](docs/architecture.md)
- [Enterprise perspective](docs/enterprise-notes.md): when to use this approach, and when not
- [Setup, IDEs and troubleshooting](docs/setup-and-troubleshooting.md)
- [Migration notes from the 2022 version](docs/migration-notes.md)
- [Validation report](docs/validation-report.md)
- [Changelog](CHANGELOG.md), [Contributing](CONTRIBUTING.md), [Security](SECURITY.md)

## Future enhancements

See the "Future improvements" section of the [validation report](docs/validation-report.md#future-improvements).

## License

[MIT](LICENSE). Copyright (c) 2022-2026 Logesh V.
