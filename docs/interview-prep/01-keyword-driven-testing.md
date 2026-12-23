# 1. Keyword-driven testing

## Beginner
**What is a keyword-driven framework?** Tests are rows in a table. Each row names an action
(the keyword), an object (the locator) and data. An engine reads the rows and runs the code
behind each keyword. Here: `TestDataCore.xlsx` + `Engine` + `ActionKeywords`.

**How is it different from data-driven testing?** Data-driven runs the *same* script with many
data rows. Keyword-driven puts the *steps themselves* in the table. Many frameworks combine
both (hybrid).

**How is it different from BDD?** BDD (Cucumber) writes behaviour as Given/When/Then sentences
mapped to step definitions. Keyword-driven is a table of actions; it is closer to a manual
test case than to a specification.

**What are the parts of a keyword-driven framework?** Test case index (TestCases sheet), steps
(PracticeHRM sheet), keyword library (`ActionKeywords`), engine (`Engine`, `KeywordRegistry`),
object repository (Locator column), utilities (Excel, config, browser factory), reports.

## Intermediate
**Generic keywords or business keywords?** Generic (`click`, `verifyText`) are reusable and few;
business keywords (`login`, `searchEmployee`) make sheets short but multiply. Start generic,
add business keywords for flows used in many cases.

**How do you switch a test off without deleting it?** The Run column (Y/N) in TestCases;
`TestCaseRunner.selectCases` skips N. Tags (`-Dkdf.tags=smoke`) select subsets.

**Why is each test case a separate JUnit test here?** IDEs and CI reports show each case by name,
one failure does not hide the others, and cases can run in parallel.

## Advanced
**How would you let non-programmers add tests safely?** Dropdown validation on the keyword column
(from the Keywords sheet), a fast offline check of every sheet (`WorkbookTest`), clear errors
with row numbers, and a practice site where they can run their sheet before the real one.

**How would you move away from Excel?** Keep the `TestStep` record and engine; add a reader for
CSV/YAML/JSON. Only `ExcelUtilities` changes. That is why the engine takes a `List<TestStep>`,
not a sheet.

## Real enterprise scenarios
- A bank has 3,000 manual regression cases in Excel. Keyword-driven lets testers convert them
  row by row while engineers build keywords.
- A UI redesign changes 40 locators. With a separate object repository (or page objects) you fix
  40 cells or classes, not 400 rows. Keeping locators in the steps sheet does not scale; know
  this trade-off.

## Common mistakes
- One Test Case ID per step (the 2022 sheet had TC01 to TC08 for one test).
- Silently skipping unknown keywords (the 2022 engine did).
- Static WebDriver shared by all tests, which rules out parallel runs.
- Hard-coding data in keywords (the 2022 `clickLinks` always clicked "Directory").

## Best practices
- Fail fast with row numbers. Validate sheets in CI before any browser starts.
- One browser per test case; always quit it.
- Keep secrets out of sheets (`${env:NAME}`).

## Trade-offs
Readability for non-coders versus refactoring support, type safety and diffable reviews.

## Performance
Browser time dominates. Parallel cases and Grid scale; reflection does not matter.

## Official documentation
- Selenium: https://www.selenium.dev/documentation/
- Robot Framework (a keyword-driven tool, for comparison): https://robotframework.org/
