# Contributing

This is a personal learning repository, but suggestions and fixes are welcome.

1. Open an issue first for anything larger than a typo, so we agree on the approach.
2. Fork, then create a branch from `main`.
3. In `Keyword_Driven_Framework/`, run `./mvnw verify` (must pass) and, for keyword or sheet
   changes, `./mvnw verify -Pui`.
4. New keyword: `@Keyword` method in `ActionKeywords` taking one `TestStep`, a row in the
   Keywords sheet, and a practice-site step that uses it.
5. Keep examples simple and explain *why* in Javadoc; this repository teaches.
6. Open a pull request using the template. CI must be green.

Style: Java 25, four-space indentation, one public class per file, lower-case packages,
no commented-out code (move history to docs). Workbook changes: describe them in the pull
request, because `.xlsx` diffs are not readable.
