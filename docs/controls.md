# Keywords for every common control (sheet "Controls")

Added in December 2026. The practice HRM site and the OrangeHRM demo have text boxes, buttons,
drop-downs and one alert, so the first 16 keywords covered only those. The `Controls` sheet adds one
test case per group of controls, CTRL_01 to CTRL_16, on public practice sites made for them, and
28 keywords they need. Each keyword is a public `@Keyword` method in `ActionKeywords` and a row in
the `Keywords` sheet (the Action Keyword dropdown of every steps sheet lists them); `WorkbookTest`
checks both.

The cases are tagged `live, controls`, so the live run (`./mvnw verify -Plive`, the "Live demo
sites" workflow) runs them; `./mvnw verify -Plive -Dkdf.tags=controls` runs only these, and
`-Dkdf.testCase=CTRL_05` one of them.

| Case | Controls | New keywords | Site |
|---|---|---|---|
| CTRL_01 | Check boxes, radio buttons | `check`, `uncheck`, `verifyChecked`, `verifyNotChecked` | the-internet /checkboxes; selenium.dev formPage.html |
| CTRL_02 | Native dropdown by value and index; multi-select | `selectByValue`, `selectByIndex`, `deselectByVisibleText`, `verifySelected` | the-internet /dropdown; selenium.dev formPage.html |
| CTRL_03 | Text box, text area, range slider, submit button | `verifyValue`, `pressKey` | selenium.dev web-form.html |
| CTRL_04 | JavaScript confirm and prompt | `dismissAlert`, `typeInPrompt` | the-internet /javascript_alerts |
| CTRL_05 | Nested frames, a form inside an iframe | `switchToFrame`, `switchToParentFrame`, `switchToDefaultContent` | the-internet /nested_frames; selenium.dev iframes.html |
| CTRL_06 | New window | `switchToNewWindow`, `closeWindow` | the-internet /windows |
| CTRL_07 | Hover menu, right-click, double-click | `hover`, `rightClick`, `doubleClick` | the-internet /hovers, /context_menu; Test Pages JavaScript events |
| CTRL_08 | Drag and drop, slider by keys, special keys | `dragAndDrop`, `pressKey` | jQuery UI droppable demo; the-internet /horizontal_slider, /key_presses |
| CTRL_09 | File upload | `uploadFile` | the-internet /upload |
| CTRL_10 | Waits for loading and for a removed element | `waitForInvisible` | the-internet /dynamic_loading/2, /dynamic_controls |
| CTRL_11 | Scrolling, a menu that follows the page | `scrollToBottom`, `scrollToElement` | the-internet /floating_menu |
| CTRL_12 | Shadow DOM | `verifyTextInShadowRoot` | practice.expandtesting.com /shadowdom |
| CTRL_13 | HTTP basic authentication, cookies, screenshot | `addCookie`, `verifyCookie` | the-internet /basic_auth (admin / admin, printed on its home page) |
| CTRL_14 | Custom dropdown, autocomplete, tooltip, date picker | (existing `selectFromCustomDropdown`, `hover`, `click`) | jQuery UI selectmenu, autocomplete, tooltip and datepicker demos |
| CTRL_15 | Web table: read a cell by its row, sort by a header | (existing `verifyText`, `click`) | the-internet /tables |
| CTRL_16 | Pop-up modal | `waitForInvisible` | the-internet /entry_ad |

Test Data formats that are new:

- `dragAndDrop`: the target's locator, for example `id=droppable`.
- `pressKey`: a Selenium key name (`TAB`, `ENTER`, `ESCAPE`, `ARROW_RIGHT`); with Locator `NA` the
  key goes to whatever has the focus.
- `uploadFile`: a file path; a missing file is created with one line of text, so the workbook needs
  no binary test file.
- `verifySelected`: every selected option, in page order, joined with `, `.
- `verifyTextInShadowRoot`: `css selector | expected text`; the Locator is the shadow host.
- `addCookie`, `verifyCookie`: `name=value`.

Not covered on purpose: file download (the browser's download folder is set when the browser
starts, which `openBrowser` does not do yet), geolocation and notifications (Chrome DevTools only),
network stubbing (a Playwright or Cypress lesson). The other learning repos have examples of them.
