# 2. Excel and Apache POI

## Beginner
**Which POI classes read .xlsx?** `XSSFWorkbook` for .xlsx, `HSSFWorkbook` for .xls. Prefer
`WorkbookFactory.create(stream)`, which picks the right one (`ExcelUtilities.readSteps`).

**Do I need both `poi` and `poi-ooxml`?** Depend on `poi-ooxml` only; it brings the matching
`poi`. The 2022 pom had poi 5.2.5 with poi-ooxml 5.4.0, a mismatch that can fail at run time.

**How do you read a cell as text?** `DataFormatter.formatCellValue(cell)` returns what Excel
shows. `cell.toString()` gives "42.0" for 42 and date serial numbers for dates.

## Intermediate
**Why try-with-resources?** It closes the stream and workbook even on errors. Otherwise the file
stays locked on Windows and memory leaks in long runs.

**How do you handle blank rows and missing cells?** `sheet.getRow(i)` can be null;
`row.getCell(i, MissingCellPolicy.RETURN_BLANK_AS_NULL)` returns null for empty cells. Check both.

**What is `getLastRowNum()`?** The zero-based index of the last row, not the count. The loop
runs `<=` it.

## Advanced
**How do you read a very large workbook?** The user model loads everything in memory. For large
files use the streaming SAX reader (`XSSFReader`) or convert to CSV.

**How do you read formula cells?** Pass a `FormulaEvaluator` to `DataFormatter`, or read the cached
value. Without it you get the formula text.

**Security?** Workbooks are input from others. Keep POI updated (XML parsing advisories), do not
open files from unknown sources in CI with high privileges, and never store secrets in them.

## Scenarios
- Tests pass on a laptop and fail on the Linux CI agent: the path used `\\` (2022
  `Constants.EXCEL_LOCATION`). Use `Path.of("src", "test", "resources", ...)`.
- A tester types 1001 as an employee ID and the script searches "1001.0": use `DataFormatter`.

## Common mistakes
Not closing workbooks; mixing POI versions; reading by column letter in many places instead of
named constants; assuming a row exists.

## Official documentation
- Apache POI: https://poi.apache.org/components/spreadsheet/
