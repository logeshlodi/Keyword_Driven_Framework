# Keyword_Driven_Framework

A learning project for the **keyword-driven** test automation pattern: test steps live in an
Excel workbook, and a small engine turns each row's *Action Keyword* into a Java method call
(Selenium WebDriver does the browser work).

> Modernization in progress. This first stage moves the project to Java 25, Selenium 4.55 and
> Apache POI 6, fixes the engine's bugs and adds unit tests and CI. Runnable suites and the full
> guide follow in the next pull requests (the next one also updates the OrangeHRM sheet's
> locators, which changed when OrangeHRM moved to version 5).

## Quick start

```bash
cd Keyword_Driven_Framework
./mvnw verify            # build and run the unit tests (no browser needed)
./mvnw compile exec:java # run the OrangeHRM sheet in a real browser
./mvnw compile exec:java -Dkdf.browser=chrome -Dkdf.headless=true
```

On Windows use `mvnw.cmd` instead of `./mvnw`. Java 25 is required; the Maven wrapper downloads
Maven 3.10.3 by itself.

## How it works

| Column in the sheet | Meaning |
|---|---|
| Test Case ID, Test Case Name, Step Description | For people reading the sheet |
| Locator | `type=value`, for example `id=username`, `css=button[type='submit']`, or `NA` |
| Action Keyword | Name of a `@Keyword` method in `ActionKeywords` |
| Test Data | Value the keyword uses (browser, URL, text), or `NA` |

`Engine` reads the rows with `ExcelUtilities`, `KeywordRegistry` finds the matching
`@Keyword` method by reflection, and `ActionKeywords` performs it with Selenium.
