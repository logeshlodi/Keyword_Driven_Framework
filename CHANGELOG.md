# Changelog

## Project folder flattened (December 2026)

- The project files moved from the `Keyword_Driven_Framework/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 2.0.0 (December 2026): modernization

### Phase 1: foundation
- Java 1.8 to 25, Maven wrapper (Maven 3.10.3), enforcer, `-Xlint:all`.
- Selenium 4.19.1 to 4.55.0; poi 5.2.5 + poi-ooxml 5.4.0 to poi-ooxml 6.0.1; WebDriverManager
  removed (Selenium Manager); SLF4J logging; JUnit 6 and AssertJ for tests.
- Framework moved to `src/main/java/com/lodi/kdf` with lower-case packages.
- Engine: `@Keyword` registry, unknown keywords fail with the row number, browser always closed.
- Fixed: `class=` locators ignored, XPath values cut at `=`, `contains("NA")`, Windows-only
  path, unclosed workbook, 300 s implicit wait per step, `clickLinks` ignoring its locator,
  numbers read as "1.0", static shared state.
- `FrameworkConfig`, `BrowserFactory` (Chrome, Firefox, Edge, headless, Grid).
- CI on Ubuntu and Windows; Dependabot; Eclipse metadata removed.

### Phase 2: runnable suites
- Practice HRM offline site; workbook rebuilt (TestCases, PracticeHRM, OrangeHRM 5, Keywords,
  Legacy_v1).
- `TestCaseRunner`: one browser per case, placeholders, evidence on failure.
- New keywords: `verifyText`, `verifyTitle`, `waitForVisible`, `selectFromCustomDropdown`,
  `acceptAlert`, `takeScreenshot`, `enterText`.
- JUnit suites (`-Pui`, `-Plive`), `parallel` profile, tag and ID filters, `WorkbookTest`.
- CI browsers (Chrome, Firefox, Edge), Selenium Grid in Docker, weekly live OrangeHRM run.

### Phase 3: documentation
- README rewrite, learning roadmap, architecture, enterprise notes, setup and
  troubleshooting, migration notes, interview prep, validation report.
- MIT licence; contributing guide, security policy, issue and pull request templates, CODEOWNERS.

## 0.0.1 (2022 to 2024)
- Eclipse Maven project: Excel-driven keywords for the OrangeHRM demo, reflection engine.
