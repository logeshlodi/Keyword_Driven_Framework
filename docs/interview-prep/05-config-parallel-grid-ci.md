# 5. Configuration, parallel runs, Grid and CI

## Beginner
**How do you run headless?** Browser options: Chrome and Edge `--headless=new`, Firefox
`-headless` (`BrowserFactory.options`). Here: `-Dkdf.headless=true`.

**Do I still need WebDriverManager?** No, since Selenium 4.6 Selenium Manager finds or downloads
drivers. It was removed from this project.

**What is Selenium Grid?** A server that runs browsers on other machines or containers. Tests
send commands to `RemoteWebDriver` at the Grid URL (`-Dkdf.remoteUrl=http://localhost:4444`).

## Intermediate
**How is configuration resolved?** System property, then environment variable, then
`kdf.properties`, then default (`FrameworkConfig.get`). CI and developers override without
editing files.

**How do you run tests in parallel safely?** No shared state: one browser per test case.
JUnit's parallel execution runs cases on a fixed pool (`-Pparallel -Dkdf.threads=2`). Without a
pool size limit JUnit may start more browsers than you expect.

**Where do secrets go?** Environment variables or a vault, injected by CI secrets. The sheet uses
`${env:NAME}`.

## Advanced
**How would you design the CI pipeline?** Fast offline job first (unit tests and sheet checks), then
browser jobs per browser and OS in a matrix, Grid in Docker for remote parity, and the flaky
external dependency (public demo) on a schedule so it does not block pull requests. Upload
reports and evidence as artifacts.

**Cloud providers (BrowserStack, Sauce Labs, LambdaTest)?** Same `RemoteWebDriver` with their URL
and vendor capabilities; keep credentials in CI secrets.

**How do you size parallelism?** By the slowest resource: Grid slots, CPU and memory of the agent,
and the application's ability to handle concurrent logins with the same user (often the real
limit: use one user per thread).

## Scenarios
- Tests pass locally and fail in CI with "element not interactable": the CI browser is headless
  with a small default window. Set a window size (`BrowserFactory` uses 1920x1080).
- A Grid in Docker cannot open `http://127.0.0.1:port`: the container has its own network.
  Use host networking or a reachable host name.

## Common mistakes
Hard-coded browser names in code; secrets in properties files; one shared test user in parallel
runs; running the public-demo suite on every pull request.

## Official documentation
- Selenium Manager: https://www.selenium.dev/documentation/selenium_manager/
- Grid: https://www.selenium.dev/documentation/grid/
- JUnit parallel execution: https://docs.junit.org/current/user-guide/#writing-tests-parallel-execution
- GitHub Actions: https://docs.github.com/actions
