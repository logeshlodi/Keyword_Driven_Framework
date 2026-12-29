# 0. How to explain this repo in an interview

Your answer to "tell me about a framework you built", then the questions that usually follow.

## Two-minute answer

"This is my keyword-driven Selenium project. I started it in 2022 as a five-class Eclipse project
and modernized it in December 2026. It is a learning repo. The test steps live in an Excel workbook,
`test-data-core.xlsx`; each row names an action keyword, a locator and some data. A small engine reads the rows and calls the Java method behind each keyword.

The stack is Java 25, Selenium 4.55.0 with Selenium Manager, Apache POI 6.0.1 for Excel, JUnit
6.1.3 and AssertJ 3.27.7, built with the Maven wrapper. The code is split into the keyword library
(`ActionKeywords`), the engine (`Engine`, `KeywordRegistry`, `TestCaseRunner`), config, a browser
factory and Excel and locator utilities.

`./mvnw verify` runs the unit tests and the workbook checks with no browser. `-Pui` runs every
practice case against a local copy of the site, one browser per case. GitHub Actions runs the build
on Ubuntu and Windows, the UI cases in Chrome, Firefox and Edge, the same cases on a Selenium Grid
in Docker, and a separate live run on public demo sites. It shows that I understand how a
table-driven framework works inside, and that I can make one safe to change."

## Design choices and why

- **Reflection with an annotation** (`@Keyword`, `KeywordRegistry`): a keyword name becomes a method
  call without a growing if/else chain, and only annotated methods can be called. The cost: a sheet typo
  shows up only at run time, so the engine fails loudly on an unknown keyword.
- **One browser per test case** (`TestCaseRunner`): cases are isolated and can run in parallel
  (`-Pparallel -Dkdf.threads=2`). The trade-off is a slower start for each case.
- **Settings from one place** (`FrameworkConfig`): system property, then environment variable, then
  `kdf.properties`, then a default. CI switches browser, headless mode or Grid URL without code changes.
- **Local practice site** (`practice/PracticeSite`): the JDK's web server serves a copy of the pages,
  so the main build never depends on a demo site. The live workflow checks the real sites.
- **The workbook is tested too** (`WorkbookTest`): every case points to steps that exist, the
  Keywords sheet matches the keyword methods, and every practice case has a live twin.

## One problem I solved

- **Situation:** in the 2022 sheet the login click used `class=.oxd-button`, an unknown locator type.
  The old engine silently reused the previous locator and clicked the password box instead.
- **Task:** make a bad sheet row fail at the row that is wrong, with a clear message.
- **Action:** `LocatorUtils.parse` now throws `IllegalArgumentException` for an unknown locator type
  or a class name with a dot, and unknown keywords stop the case instead of being skipped.
- **Result:** the validation report records a broken copy of the workbook failing at row 16 with the
  expected and actual text, and a screenshot and page source saved.

## Follow-up questions to expect

**How does the engine find the method for a keyword?** `KeywordRegistry` scans `ActionKeywords`
with `getMethods()` and keeps the ones marked `@Keyword`, including aliases such as `goToUrl`.

**How do you run only some cases?** The Run column (Y/N) in the TestCases sheet, plus
`-Dkdf.tags=smoke` or `-Dkdf.testCase=PRAC_03` (`TestCaseRunner.selectCases`).

**Why does each case show up as its own JUnit test?** `PracticeSiteSuiteTest` uses
`@ParameterizedTest` with `@MethodSource`, so IDEs and CI list each case by name.

**When would you not choose keyword-driven?** When the team are all developers and the flows change
often. Code-first page objects are easier to refactor (see `docs/enterprise-notes.md`).

## If they ask what you would improve

- A `runTestCase` keyword for reusable components, such as one shared login case.
- A locator sheet or page objects so each locator is defined once.
- Soft verification (`softVerifyText`) that collects failures and reports them at the end.
