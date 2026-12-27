# Setup, IDEs and troubleshooting

## Step-by-step setup

1. Install Java 25 (Temurin, Oracle or your vendor). Check: `java -version`.
2. Clone: `git clone https://github.com/logeshlodi/project-keyword-driven-selenium.git`
3. `cd project-keyword-driven-selenium`
4. `./mvnw verify` (Windows: `mvnw.cmd verify`). The first run downloads Maven and libraries.
5. `./mvnw verify -Pui` opens Chrome and runs the practice cases.

## IDE configuration

**IntelliJ IDEA.** File > Open > select `pom.xml` > Open as Project.
Set the Project SDK to 25 (File > Project Structure). Run a suite with the green arrow next to
`PracticeSiteSuiteTest`; JUnit tags are ignored in the IDE, so the browser opens. Run
`Engine.main` for the driver script.

**Eclipse.** File > Import > Maven > Existing Maven Projects > select the
`project-keyword-driven-selenium` folder. Eclipse 2025-09 or newer supports Java 25. The old
`.classpath` and `.settings` files were removed because they pinned Java 1.8; m2e creates them.

**VS Code.** Install the recommended extensions (`.vscode/extensions.json`: Extension Pack for
Java). Open the repository folder; the Testing panel lists the JUnit tests.

## CI

`.github/workflows/ci.yml` runs on every push to main and every pull request:
`verify` (Ubuntu, Windows), `ui` (Chrome and Firefox on Ubuntu, Edge on Windows, two cases at a
time) and `grid` (Chrome and Firefox in Docker). `.github/workflows/live.yml` runs every live
case (LIVE_01 to LIVE_05: the OrangeHRM 5 demo, Demo Web Shop and the-internet) every Monday at
03:30 UTC, from the Actions tab (Run workflow), and on pull requests that change the workbook,
the keywords or the engine. It is not a required check, and its job summary lists each case's result. Reports and evidence are
attached to each run as artifacts.

## Docker

`docker-compose.yml` has one profile per browser. The containers use host networking so the
browser can open the practice site on 127.0.0.1. On Docker Desktop turn on host networking
(Settings > Resources > Network). Watch the browser at http://localhost:7900 (password `secret`).

## Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `Java 25 or newer is required` | `JAVA_HOME` points to an older JDK. Point it to JDK 25. |
| `SessionNotCreatedException` | Browser not installed, or Selenium Manager could not download the driver (proxy). Set `SE_PROXY` (Selenium Manager's proxy setting) or install the driver and put it on `PATH`. |
| `Unknown keyword 'x' at row N` | Typo in the Action Keyword column. Use the dropdown; the Keywords sheet lists the names. |
| `Unknown locator type` / `type=value` | Locator cell is not `type=value`. See the supported types in the README. |
| `className takes a single class name` | Use `css=.my-class` for a dotted or compound class. |
| `Expected text containing ...` | The page differs from the sheet. Open `target/evidence/<ID>.png` and `.html`. |
| `TimeoutException` on the live suite | The public demo is slow or changed. Rerun with `-Dkdf.timeoutSeconds=30`, then compare the page with the locators in the case's steps sheet (OrangeHRM or DemoWebShop). |
| Excel says the file is locked | Close the workbook in Excel before a run; `~$test-data-core.xlsx` is Excel's lock file (ignored by Git). |
| Grid run cannot open the practice site | The browser container must use host networking (see Docker above). |
| Parallel run opens more browsers than expected | Use `-Pparallel -Dkdf.threads=N`; the profile sets the JUnit pool size. |
