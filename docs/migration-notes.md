# Migration notes: 2022 version to 2.0

| Before (2022-2024) | Now | Why |
|---|---|---|
| `src/test/java/com/actionKeywords/ActionKeywords` | `src/main/java/com/lodi/kdf/actionkeywords/ActionKeywords` | Lower-case packages; framework in `main`, tests in `test`. |
| `com.constants.Constants` | `com.lodi.kdf.constants.Constants` | Same, plus sheet names and locator aliases. |
| `com.executionEngine.Engine` | `com.lodi.kdf.executionengine.Engine` (+ `KeywordRegistry`, `TestCaseRunner`) | Registry and runner split out of the engine. |
| `com.utilities.ExcelUtilities` (static fields) | `com.lodi.kdf.utilities.ExcelUtilities.readSteps/readTestCases` returning records | No shared state; files closed. |
| `com.utilities.Locators` | same name, new `parse` method | One parser with aliases and errors. |
| `public static void openBrowser()` | `@Keyword public void openBrowser(TestStep step)` | Instance methods; the step is passed in. |
| WebDriverManager | Selenium Manager (built in) | Fewer dependencies; critical WDM advisory gone with it. |
| Java 1.8, Selenium 4.19.1, poi 5.2.5 + poi-ooxml 5.4.0 | Java 25, Selenium 4.55.0, poi-ooxml 6.0.1 | Current LTS and libraries; POI versions now always match. |
| Sheet "OrangeHRM" with OrangeHRM 4 locators, IDs TC01 to TC08 per step | Sheet "OrangeHRM" with OrangeHRM 5 locators, one ID (LIVE_01) per test case | The demo moved to version 5; an ID names a test case, not a step. |
| Sheet "Sheet1" | Sheet "Legacy_v1" | Kept for history only. |
| Run: Engine.main in Eclipse | `./mvnw verify -Pui`, `./mvnw compile exec:java`, or the IDE | Repeatable from the command line and CI. |

Old keywords still work: `enterUserName`, `enterPassword`, `click`, `clickLinks`,
`selectQALead`, and `closeURL` (alias of `closeBrowser`). `clickLogin`, `clickDirectory` and
`clickSearch` from Legacy_v1 were removed in 2022 already; use `click` with a locator.

## Shared naming convention (December 2026)

Package, class and file names now follow the convention shared by all of Logesh's learning repos.
The table above shows the names as they were in 2.0. Keyword names, sheet names, the `kdf.*`
settings and the behaviour did not change, and CI runs the same tests.

| 2.0 | Now | Why |
|---|---|---|
| `com.lodi.kdf.*` | `io.github.logeshlodi.keyworddriven.*` | One base package for every repo |
| `com.lodi.kdf.utilities` | `io.github.logeshlodi.keyworddriven.utils` | Same short package name in every repo |
| `ExcelUtilities`, `ExcelUtilitiesTest` | `ExcelUtils`, `ExcelUtilsTest` | Helper classes end in `Utils` |
| `Locators`, `LocatorsTest` | `LocatorUtils`, `LocatorUtilsTest` | Same |
| `src/test/resources/TestDataCore.xlsx` | `src/test/resources/test-data-core.xlsx` | Data files are lowercase kebab-case; `kdf.workbook` and `Constants.DEFAULT_WORKBOOK` point at the new name, sheets unchanged |
| `com.lodi:keyword-driven-framework` | `io.github.logeshlodi:project-keyword-driven-selenium` | The artifactId is the repo's planned new name |
