# Architecture

## The flow of one run

```mermaid
sequenceDiagram
    participant J as JUnit (PracticeSiteSuiteTest) or Engine.main
    participant R as TestCaseRunner
    participant X as ExcelUtilities
    participant E as Engine
    participant K as KeywordRegistry
    participant A as ActionKeywords
    participant B as Browser
    J->>R: selectCases(tags)
    R->>X: readTestCases()  (Run = Y, tags, IDs)
    loop each test case
        J->>R: run(testCase)
        R->>X: readSteps(sheet, id)
        R->>R: resolve ${baseUrl}, ${env:NAME}
        R->>A: new ActionKeywords(config)
        loop each step
            R->>E: execute(step)
            E->>K: require(keyword)
            K-->>E: Method
            E->>A: method.invoke(step)
            A->>B: Selenium commands
        end
        R->>A: close()  (always, even on failure)
    end
```

## Components

| Class | Responsibility |
|---|---|
| `ExcelUtilities` | Reads TestCases and steps sheets into `TestCase` and `TestStep` records. |
| `TestStep`, `TestCase` | Immutable rows. A step parses its own locator and checks its own Test Data. |
| `Locators` | `type=value` to `By`, with short aliases and clear errors. |
| `Variables` | `${baseUrl}` and `${env:NAME}` placeholders. |
| `KeywordRegistry` | Finds `@Keyword` methods once; case-insensitive lookup; rejects duplicates and bad signatures. |
| `Engine` | Runs steps in order through the registry; wraps failures with the row number. |
| `ActionKeywords` | The keyword library. One instance per test case owns one browser. |
| `BrowserFactory`, `BrowserType` | Creates Chrome, Firefox or Edge, local or remote, headless or not. |
| `FrameworkConfig` | System property, then environment variable, then `kdf.properties`, then default. |
| `TestCaseRunner` | Selects cases, runs one in isolation, saves evidence on failure. |
| `PracticeSite` | Serves the offline practice pages on a free loopback port. |

## Design patterns used, and why

| Pattern | Where | Why here |
|---|---|---|
| Keyword-driven (table-driven) testing | The whole project | Test logic lives in a table that non-programmers can read and edit. |
| Command / reflection dispatch | `KeywordRegistry`, `Engine` | A keyword name becomes a method call without a growing if/else chain. |
| Annotation-based registration | `@Keyword` | Only intended methods are callable; aliases keep old sheets working. |
| Factory | `BrowserFactory`, `Locators.parse` | One place knows how to build each browser or locator. |
| Value objects (records) | `TestStep`, `TestCase` | Immutable data passed explicitly instead of static fields. |
| Externalized configuration | `FrameworkConfig` | Same code runs locally, in CI and on Grid. |
| Resource ownership (try-with-resources) | `ActionKeywords`, `PracticeSite`, `ExcelUtilities` | Browsers, servers and files are always closed. |

Patterns not used on purpose: Page Object Model (the sheet *is* the page description in this
style; mixing both is a hybrid framework, see enterprise notes), dependency injection
containers (five collaborators do not need one), Singleton WebDriver (it prevents parallel runs).

## Keyword reference

| Keyword | Locator | Test Data | Does |
|---|---|---|---|
| `openBrowser` | NA | chrome, firefox, edge | Starts the browser (`-Dkdf.browser` overrides). |
| `gotoURL` (`goToUrl`) | NA | URL | Opens the URL. |
| `enterText` (`typeText`), `enterUserName`, `enterPassword` | required | text | Clears and types. |
| `click` | required | NA | Waits until clickable, clicks. |
| `clickLinks` | required | NA | Moves the mouse to the link, clicks. |
| `selectByVisibleText`, `selectQALead` | required | option text | Native `<select>`. |
| `selectFromCustomDropdown` | required | option text | Div-based dropdown: click, then click `role=option`. |
| `waitForVisible` | required | NA | Waits until shown. |
| `verifyText` (`assertText`) | required | expected text | Text contains the value. |
| `verifyTitle` (`assertTitle`) | NA | expected title | Title equals the value. |
| `acceptAlert` | NA | expected text or NA | Accepts an alert, checks its text. |
| `takeScreenshot` | NA | file name or NA | Screenshot and page source in `target/evidence`. |
| `closeBrowser` (`closeURL`) | NA | NA | Quits the browser. |

The Keywords sheet in the workbook holds the same list; `WorkbookTest` fails when the two
drift apart.
