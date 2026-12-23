# Learning roadmap

Work through these steps in order. Each step names the files to read and a small exercise.
Run `./mvnw verify` after every change; it takes about 10 seconds and needs no browser.

| # | Topic | Read | Try this |
|---|---|---|---|
| 1 | Installation and project setup | README "Prerequisites", `pom.xml`, `mvnw` | Run `./mvnw verify`. Open the project in your IDE as a Maven project. |
| 2 | What a keyword-driven test looks like | `TestDataCore.xlsx` sheets TestCases and PracticeHRM | Read PRAC_01 row by row and say what the browser will do. |
| 3 | Reading Excel safely | `utilities/ExcelUtilities.java`, `ExcelUtilitiesTest` | Add a step whose Test Data is the number 5 and check it is read as "5", not "5.0". |
| 4 | Locators from text | `utilities/Locators.java`, `LocatorsTest` | Change a locator to `xpath=//button[@type='submit']` and run `-Pui`. |
| 5 | The engine, then and now | `executionengine/Engine.java` Javadoc, sheet Legacy_v1 | Explain why version 1 needed an engine change for every new keyword. |
| 6 | Reflection and the registry | `executionengine/KeywordRegistry.java`, `actionkeywords/Keyword.java` | Type `clickk` in a sheet and read the error message. |
| 7 | The keyword library | `actionkeywords/ActionKeywords.java` | Add a keyword `verifyUrlContains`, document it in the Keywords sheet, use it. |
| 8 | Waits | `waitForVisible`, `verifyText`, the delayed text on `dashboard.html` | Run PRAC_01 with `-Dkdf.timeoutSeconds=1`: the welcome text appears after 1.5 s, so `waitForVisible` fails. Explain why `Thread.sleep(2000)` would be worse than a longer timeout. |
| 9 | Dropdowns and alerts | `selectByVisibleText`, `selectFromCustomDropdown`, `acceptAlert`, `directory.html` | Try `selectByVisibleText` on the Location dropdown and read the exception. |
| 10 | Test cases, tags and isolation | `executionengine/TestCaseRunner.java`, `suites/PracticeSiteSuiteTest.java` | Set PRAC_02 Run to N; run `-Pui -Dkdf.tags=negative`. |
| 11 | Configuration and secrets | `config/FrameworkConfig.java`, `kdf.properties`, `utilities/Variables.java` | Put `${env:KDF_DEMO_PASSWORD}` in PRAC_01 and run with the variable set. |
| 12 | Parallel, Grid, Docker, CI | `pom.xml` profiles, `docker-compose.yml`, `.github/workflows/` | Run `-Pui,parallel -Dkdf.threads=2`, then the same on Grid in Docker. |

After step 12, read [enterprise-notes.md](enterprise-notes.md) and the
[interview prep](interview-prep/README.md).

## How the topics map to a wider Selenium course

This repository is about the keyword-driven pattern, so it covers the Selenium topics that a
keyword library needs: locators, waits, forms, native and custom dropdowns, alerts,
screenshots, cross-browser, headless, Grid and CI. Frames, windows, Shadow DOM, file upload
and JavaScript execution are natural next keywords (see the validation report's future list).
