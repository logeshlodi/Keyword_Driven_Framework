# 4. Locators, waits and the keyword library

## Beginner
**Which locator strategies does Selenium have?** id, name, className, tagName, linkText,
partialLinkText, cssSelector, xpath (see `LocatorUtils`). Prefer id, name or CSS; use XPath for text
or complex relations.

**Implicit or explicit wait?** Explicit (`WebDriverWait` + `ExpectedConditions`) waits for a
specific condition. Do not mix with implicit waits; Selenium's docs warn the timings combine
unpredictably. The 2022 code set a 300-second implicit wait on every step.

**Why does `Select` fail on some dropdowns?** It works only on native `<select>`. Div-based
dropdowns (OrangeHRM 5, React, Angular) need click-to-open and click-the-option
(`selectFromCustomDropdown`, `directory.html`).

## Intermediate
**Why parse locators with `indexOf('=')` and not `split("=")`?** Values can contain `=`
(`xpath=//a[@href='x?a=b']`). Split only at the first one.

**How do you check text without flaky timing?** Wait for the condition
(`textToBePresentInElementLocated`) instead of reading once. `verifyText` does this and reports
actual versus expected on timeout.

**How do you handle alerts?** `wait.until(alertIsPresent())`, read `getText()`, then `accept()`
(`acceptAlert`).

## Advanced
**How do you keep a growing keyword library maintainable?** Small generic keywords, one
responsibility each, clear errors, tests for the non-browser parts, a Keywords sheet that is
checked against the code, and split classes by area when it grows.

**How do you debug a failure in CI you cannot reproduce?** Evidence: screenshot and page
source per failed case (`saveEvidence`), plus the row number, keyword, expected and actual.

**Thread safety?** One `ActionKeywords` (and one WebDriver) per test case. Never a static driver.

## Scenarios
- The login click "worked" but the test failed later: in the 2022 sheet `class=.oxd-button` was
  not a known locator type, so the previous locator (the password box) was clicked. Now unknown
  types fail at that row, and `className` with a dot suggests `css=`.
- A public demo moved from OrangeHRM 4 to 5; IDs like `searchBtn` disappeared. Keep a local
  practice site for CI and a scheduled live run to notice such changes.

## Common mistakes
`Thread.sleep`; absolute XPaths; not quitting the browser; one long timeout for everything.

## Official documentation
- Waits: https://www.selenium.dev/documentation/webdriver/waits/
- Locators: https://www.selenium.dev/documentation/webdriver/elements/locators/
- Select lists: https://www.selenium.dev/documentation/webdriver/support_features/select_lists/
