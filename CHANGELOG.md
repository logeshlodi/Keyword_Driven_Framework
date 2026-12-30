# Changelog

## Unreleased

- Added 28 keywords and a `Controls` sheet so every common control has a keyword and a test case:
  check boxes and radios, native dropdowns by value and index, multi-selects, confirm and prompt,
  frames, windows, hover, right- and double-click, drag and drop, keys, file upload, waits for
  invisible elements, scrolling, shadow DOM, basic auth and cookies. Cases CTRL_01 to CTRL_16 run in
  the live run (tags `live, controls`) on the-internet, Selenium's test pages, jQuery UI demos, Test
  Pages and Expand Testing. Every steps sheet's Action Keyword dropdown lists the new keywords. See
  [docs/controls.md](docs/controls.md).

- Renamed to the naming convention shared by all the learning repos: package
  `io.github.logeshlodi.keyworddriven` (was `com.lodi.kdf`), `utilities` is now `utils`,
  `ExcelUtilities` is now `ExcelUtils`, `Locators` is now `LocatorUtils`, the workbook is
  `test-data-core.xlsx` (was `TestDataCore.xlsx`; sheet and keyword names unchanged), and the Maven
  coordinates are `io.github.logeshlodi:project-keyword-driven-selenium`. Behaviour, the `kdf.*`
  settings and the tests CI runs are unchanged. See `docs/migration-notes.md`.

### Interview notes (December 29, 2026)

- Added `docs/interview-prep/00-how-to-explain-this-repo.md`: a two-minute answer, design choices
  with their trade-offs, one problem solved (STAR), follow-up questions and what to improve next.
  Linked first from the interview-prep README and from the main README.

## Every case runs live (December 2026)

- The live run had one case (LIVE_01); PRAC_01 to PRAC_04 ran only on the local Practice HRM site.
  Each now has a live twin: LIVE_02 (login), LIVE_03 (wrong password) and LIVE_05 (custom
  Location dropdown and Reset) on the OrangeHRM 5 demo; LIVE_04 (native select search) on
  Tricentis' Demo Web Shop, new sheet `DemoWebShop`, because OrangeHRM 5 has no native select;
  LIVE_05's alert on the-internet.herokuapp.com, because OrangeHRM has no JavaScript alerts.
- `WorkbookTest.everyPracticeCaseHasALiveTwin` keeps every practice case paired with a live one.
- `live.yml` ("Live demo sites") also runs on pull requests that change the workbook, keywords or
  engine (not a required check) and lists each case's result in the job summary.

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
