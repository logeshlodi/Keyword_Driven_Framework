# Keyword_Driven_Framework

A learning project for the **keyword-driven** test automation pattern: test steps live in an
Excel workbook, and a small engine turns each row's *Action Keyword* into a Java method call
(Selenium WebDriver does the browser work).

> Modernization in progress: Java 25, Selenium 4.55, Apache POI 6, a local practice site and
> CI are done. The full guide, interview prep and validation report come in the next pull request.

## Quick start

```bash
cd Keyword_Driven_Framework
./mvnw verify                       # unit tests and workbook checks (no browser, about 10 s)
./mvnw verify -Pui                  # every practice test case in Chrome, one JUnit test each
./mvnw verify -Pui -Dkdf.headless=true -Dkdf.browser=firefox
./mvnw verify -Pui,parallel -Dkdf.threads=2   # two browsers at a time
./mvnw verify -Pui -Dkdf.tags=smoke           # only cases tagged smoke
./mvnw compile exec:java -Dkdf.tags=practice  # the driver script (Engine.main) with a summary
./mvnw verify -Plive                # the OrangeHRM 5 public demo (needs the internet)
```

On Windows use `mvnw.cmd` instead of `./mvnw`. Java 25 is required; the wrapper downloads
Maven 3.10.3 and Selenium Manager downloads the browser drivers.

Selenium Grid in Docker:

```bash
docker compose --profile chrome up -d
./mvnw verify -Pui -Dkdf.remoteUrl=http://localhost:4444 -Dkdf.headless=true
docker compose --profile chrome down
```

To click through the practice site yourself:
`./mvnw compile exec:java -Dexec.mainClass=com.lodi.kdf.practice.PracticeSite`, then open
http://127.0.0.1:8080/login.html (user `Admin`, password `admin123`).

## How it works

The workbook `src/test/resources/TestDataCore.xlsx` has five sheets:

| Sheet | Purpose |
|---|---|
| TestCases | One row per test case: ID, description, steps sheet, Run (Y/N), tags |
| PracticeHRM | Steps for the local Practice HRM site (runs offline, used in CI) |
| OrangeHRM | Steps for the OrangeHRM 5 public demo (live) |
| Keywords | Every keyword with what it needs; the Action Keyword dropdowns read from it |
| Legacy_v1 | The first layout, kept to show how the framework grew |

A steps sheet has these columns:

| Column in the sheet | Meaning |
|---|---|
| Test Case ID, Test Case Name, Step Description | For people reading the sheet |
| Locator | `type=value`, for example `id=username`, `css=button[type='submit']`, or `NA` |
| Action Keyword | Name of a `@Keyword` method in `ActionKeywords` |
| Test Data | Value the keyword uses (browser, URL, text), or `NA`. `${baseUrl}` is the practice site; `${env:NAME}` reads an environment variable |

`TestCaseRunner` picks the TestCases rows to run and gives each its own browser. `Engine` runs
the rows with `ExcelUtilities`, `KeywordRegistry` finds the matching
`@Keyword` method by reflection, and `ActionKeywords` performs it with Selenium.

When a case fails, its screenshot and page source are saved in `target/evidence`.
