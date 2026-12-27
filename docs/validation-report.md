# Validation report

Repository: `logeshlodi/Keyword_Driven_Framework`. Reviewed and modernized on 23 December 2026
in three pull requests (#3 foundation, #4 runnable suites, #5 documentation). Baseline: `main`
at `ecc6cbc` (May 2025).

## Executive summary

| Area | Before | After | Notes |
|---|---|---|---|
| **Overall** | **32/100** | **86/100** | |
| Learning quality | 45 | 88 | Same idea and class names; roadmap, history sheet, Javadoc on every change. |
| Enterprise readiness | 15 | 80 | Config, headless, Grid, parallel, evidence, CI matrix. Excel stays a limit (see risks). |
| Interview readiness | 10 | 85 | Five topic guides with scenarios taken from this code's own bugs. |
| Code quality | 30 | 88 | No static state, explicit waits, clear errors, 71 unit tests. |
| Maintainability | 30 | 85 | Registry, small classes, Dependabot, sheet checks in CI. |
| Documentation | 2 | 90 | The README was one line. |

Scores are a reviewer's judgement against the goals in the modernization brief, not a tool
metric.

**What did not work before.** Nothing ran under Maven (the only entry point was `main` in
`src/test/java`). The OrangeHRM sheet used OrangeHRM 4 locators (`searchDirectory_job_title`,
`searchBtn`) that no longer exist. The login click row used `class=.oxd-button`, an unknown
locator type, so the engine silently reused the previous locator and clicked the password
box. The workbook path only worked on Windows.

## Validation results

| Check | Result |
|---|---|
| `./mvnw verify` (JDK 25, Linux, locally) | 71 tests, 0 failures |
| CI `verify` on Ubuntu and Windows | Pass |
| CI `ui`: Chrome and Firefox on Ubuntu, Edge on Windows, 2 cases in parallel | 4/4 cases pass on each |
| CI `grid`: Chrome and Firefox on Selenium Grid in Docker | 4/4 cases pass on each |
| Grid in Docker locally (Chrome, Firefox; serial and `-Pparallel -Dkdf.threads=2`) | 4/4 pass; pool limited to 2 confirmed in the log |
| Live OrangeHRM 5 demo (`LIVE_01`), run once in GitHub Actions on 23 Dec 2026 | Pass (52 s) |
| Live run with every live twin (`LIVE_01` to `LIVE_05`: OrangeHRM 5, Demo Web Shop, the-internet), GitHub Actions, 27 Dec 2026 | 5 of 5 pass, none skipped |
| `Engine.main` via `exec:java -Dkdf.tags=practice` | "4 passed, 0 failed" |
| Failure path (broken copy of the workbook) | Fails at row 16 with expected and actual text; screenshot and page source saved |
| `surefire-report:report-only` | Writes `target/reports/surefire.html` |
| Not validated | Local (non-Grid) Chrome, Firefox and Edge on a desktop, and Eclipse import; this sandbox has no desktop browser or IDE. CI covers the same code paths on hosted runners. |

## File-by-file review

| File | Purpose | Problems found | Changes and reason | Breaking |
|---|---|---|---|---|
| `README.md` | Project front page | One line | Full guide: objectives, stack, architecture, commands, config, workbook, links | No |
| `Keyword_Driven_Framework/pom.xml` | Build | Java 1.8; Selenium 4.19.1; poi 5.2.5 vs poi-ooxml 5.4.0; unused WebDriverManager; no test deps, plugins or profiles | Java 25, current versions in properties, enforcer, `-Xlint`, surefire tag groups, `ui`/`live`/`parallel` profiles, exec plugin, report plugin | Needs JDK 25 |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper` | Maven wrapper (new) | None existed | Same Maven 3.10.3 everywhere | No |
| `.classpath`, `.project`, `.settings/*` | Eclipse metadata | Pinned to Java 1.8 | Removed; import as a Maven project | Re-import in Eclipse |
| `.gitignore` (project), `target/.gitignore` | Ignore rules | `target/.gitignore` was committed build output | One root `.gitignore` | No |
| `ActionKeywords.java` | Keyword library | Static driver; 300 s implicit wait per step; `clickLinks` hard-coded "Directory"; browser never quit; dead commented code | Instance per case, explicit waits, locators from the step, `AutoCloseable`, 7 new keywords, evidence capture, aliases for old names | Package and signatures (see migration notes) |
| `Constants.java` | Fixed values | Windows-only `\\` path; path duplicated in two other classes | `Path.of`, sheet names, aliases, final class | Package |
| `Engine.java` | Execution engine | Looped all public methods per row; unknown keyword skipped silently; `getMethods()` could call `wait`/`getClass`; commented if/else block | Registry-based, fails with row number, history moved to Javadoc, `main` is now a driver script with a summary | Package |
| `ExcelUtilities.java` | Excel reader | Public static fields; workbook never closed; `toString()` gave "42.0"; `split("=")[1]`; `contains("NA")`; hard-coded sheet name | Returns records, try-with-resources, `DataFormatter`, blank-row handling, TestCases reader | API |
| `Locators.java` | Locator factory | No parsing; caller switch missed `class` | `parse` with aliases and clear errors; factory methods kept for teaching | Additive |
| `TestDataCore.xlsx` | Test data | OrangeHRM 4 locators; one ID per step; unknown locator type; Windows path metadata; extra "Sheet1" | Rebuilt: TestCases, PracticeHRM, OrangeHRM 5, Keywords (with dropdown validation), Legacy_v1 | Sheet layout (old sheet kept as Legacy_v1) |
| New main classes | `Keyword`, `KeywordRegistry`, `StepFailedException`, `TestCaseRunner`, `TestStep`, `TestCase`, `Variables`, `FrameworkConfig`, `BrowserFactory`, `BrowserType`, `PracticeSite` | n/a | See [architecture.md](architecture.md) | No |
| `practice-site/*` | Offline practice pages (new) | n/a | Login, dashboard (delayed text), directory (native and custom dropdowns, alert) | No |
| `kdf.properties`, `simplelogger.properties`, `junit-platform.properties` | Settings (new) | n/a | Defaults, log format, JUnit parallel switch | No |
| Tests (`src/test/java`, 12 classes) | New | No tests existed | 10 offline test classes (71 tests, `WorkbookTest` among them) and two browser suites | No |
| `docker-compose.yml` | Grid (new) | n/a | Chrome, Firefox, Edge profiles | No |
| `.github/workflows/ci.yml`, `live.yml` | CI (new) | No CI | verify, ui, grid jobs; weekly live run | No |
| `.github/dependabot.yml` | Updates (new) | Only default Dependabot | Grouped Maven and Actions updates | No |
| `.gitattributes` | Line endings (new) | n/a | LF everywhere, CRLF for `.cmd`, binary `.xlsx` | No |
| Community files | New | None | LICENSE (MIT), CONTRIBUTING, SECURITY, CHANGELOG, templates, CODEOWNERS, `.vscode/extensions.json` | No |

## Dependency report

| Dependency | Before | After | Note |
|---|---|---|---|
| Java | 1.8 | 25 | Current LTS |
| Maven | any | 3.10.3 (wrapper), 3.9+ enforced | |
| selenium-java | 4.19.1 | 4.55.0 | Latest stable on Maven Central, 23 Dec 2026 |
| poi | 5.2.5 | (via poi-ooxml) 6.0.1 | Was mismatched with poi-ooxml |
| poi-ooxml | 5.4.0 | 6.0.1 | |
| webdrivermanager | 6.1.0 | removed | Selenium Manager replaces it; had a critical advisory before 6.1.0 |
| slf4j-api, slf4j-simple | none | 2.0.20 | |
| log4j-to-slf4j | none | 2.26.1 | Routes POI's logging |
| junit-jupiter (BOM) | none | 6.1.3 | |
| assertj-core | none | 3.27.7 | |
| maven-compiler-plugin | 3.13.0 | 3.16.0 | |
| surefire, surefire-report, enforcer | none | 3.7.0 | |
| exec-maven-plugin | none | 3.8.0 | |
| GitHub Actions | none | checkout v7, setup-java v6, upload-artifact v7 | |

Not adopted: milestone or beta releases (JUnit 6.2.0-M1, compiler plugin 4.0.0-beta, Maven
4 RC, Log4j 3 beta, AssertJ 4.0.0-M1). Recommended later: Allure or ExtentReports for richer
reports, if the HTML surefire report is not enough.

## Code quality report

- Duplicate code: workbook path existed three times; now one constant. Login steps repeat in
  the practice sheet on purpose (each case is self-contained; see future work for reusable
  components).
- Complexity: the largest method is `ActionKeywords.saveEvidence` (about 20 lines); no method
  has nested loops over rows and methods any more.
- Naming: packages lower case; `ExcelUtilities`, `Locators`, `Engine`, `ActionKeywords` kept for
  continuity (later renamed to `ExcelUtils` and `LocatorUtils` by the shared naming convention; see
  [migration-notes.md](migration-notes.md)). `gotoURL` kept as the keyword name, `goToUrl` added as an alias.
- Test quality: unit tests cover parsing, Excel reading, registry, engine, config, variables,
  browser options and the practice server without a browser; browser suites run in CI.
- Coverage observations: every non-browser class has tests. Browser keywords are covered
  through the practice suites rather than mocks.

## Compatibility report

| Item | Supported |
|---|---|
| Java | 25+ (enforced) |
| Maven | 3.9+ (wrapper uses 3.10.3) |
| Gradle, Node | Not used |
| Browsers | Chrome, Firefox, Edge (current versions via Selenium Manager); Selenium Grid 4 |
| OS | Linux and Windows tested in CI; macOS expected to work (same JDK and Selenium code) |
| IDEs | IntelliJ IDEA, Eclipse 2025-09+, VS Code with the Java extension pack |

## Risk report

**High**
- The public demo sites (OrangeHRM 5, Demo Web Shop, the-internet) can change or go offline.
  Mitigated: the live run is not a required check, and the practice site carries the pull
  request checks.

**Medium**
- Excel is binary: changes are hard to review and merge. Mitigated by `WorkbookTest` and the
  PR template's request to describe sheet changes. Long term: CSV or YAML steps.
- Locators live in the steps sheets; a UI redesign means editing many rows.

**Low**
- `selenium/standalone-*:latest` images in Docker Compose can change; pin a tag if a run must be
  reproducible.
- A stale branch from a merged Dependabot pull request
  (`dependabot/maven/.../org.apache.poi-poi-ooxml-5.4.0`) and a temporary `scratch/live-check`
  branch from this review remain on GitHub; both can be deleted.

## Future improvements

**High priority**
- Reusable components: a `runTestCase` keyword (for example a shared login case) to remove the
  repeated login steps.
- A locator sheet or page objects so locators are defined once (hybrid framework).

**Medium priority**
- More keywords for the remaining Selenium topics: frames, windows, Shadow DOM, file upload and
  download, JavaScript execution, keyboard actions, tables.
- Soft verification (`softVerifyText`) that collects failures and reports them at the end.
- Allure or ExtentReports with a step-level timeline and the evidence attached.
- CSV or YAML step files next to Excel, chosen by `kdf.workbook`'s extension.

**Nice to have**
- A Dockerfile that runs the suite in a container (`eclipse-temurin:25` + Grid).
- Retry of a failed case once in CI, reported as flaky.
- Cloud grid profile (BrowserStack, Sauce Labs, LambdaTest) with credentials from CI secrets.
