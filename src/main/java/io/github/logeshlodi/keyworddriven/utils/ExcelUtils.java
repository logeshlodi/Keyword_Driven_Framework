package io.github.logeshlodi.keyworddriven.utils;

import static io.github.logeshlodi.keyworddriven.constants.Constants.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Row.MissingCellPolicy;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads the steps of one sheet into {@link TestStep} values.
 *
 * <p>Changes from the first version, and why:
 * <ul>
 *   <li>try-with-resources closes the file and the workbook, so the file is not left locked on Windows.</li>
 *   <li>{@link WorkbookFactory} opens both .xlsx and old .xls files.</li>
 *   <li>{@link DataFormatter} returns the text Excel shows; {@code cell.toString()} turned 123 into "123.0".</li>
 *   <li>Missing cells and blank rows are handled instead of throwing NullPointerException.</li>
 *   <li>The method returns data instead of filling static fields.</li>
 * </ul>
 */
public final class ExcelUtils {

    private static final DataFormatter FORMATTER = new DataFormatter();

    private ExcelUtils() {
    }

    /** Every step of a sheet, in sheet order. */
    public static List<TestStep> readSteps(Path workbook, String sheetName) throws IOException {
        try (InputStream in = Files.newInputStream(workbook); Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = sheet(book, sheetName, workbook);
            List<TestStep> steps = new ArrayList<>();
            for (int index = sheet.getFirstRowNum() + 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null || text(row, KEYWORD_COLUMN).isEmpty()) {
                    continue; // blank row or a row without a keyword
                }
                steps.add(new TestStep(index + 1,
                        text(row, TEST_CASE_ID_COLUMN),
                        text(row, TEST_CASE_NAME_COLUMN),
                        text(row, STEP_DESCRIPTION_COLUMN),
                        text(row, LOCATOR_COLUMN),
                        text(row, KEYWORD_COLUMN),
                        text(row, DATA_COLUMN)));
            }
            return List.copyOf(steps);
        }
    }

    /** The steps of one test case: the rows whose Test Case ID matches. */
    public static List<TestStep> readSteps(Path workbook, TestCase testCase) throws IOException {
        List<TestStep> steps = readSteps(workbook, testCase.stepsSheet()).stream()
                .filter(step -> step.testCaseId().equalsIgnoreCase(testCase.id()))
                .toList();
        if (steps.isEmpty()) {
            throw new IllegalArgumentException("No steps for " + testCase.id() + " in sheet '"
                    + testCase.stepsSheet() + "' of " + workbook);
        }
        return steps;
    }

    /**
     * Reads the TestCases sheet: Test Case ID, Description, Steps Sheet, Run (Y/N), Tags
     * (comma separated).
     */
    public static List<TestCase> readTestCases(Path workbook) throws IOException {
        try (InputStream in = Files.newInputStream(workbook); Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = sheet(book, TEST_CASES_SHEET, workbook);
            List<TestCase> cases = new ArrayList<>();
            for (int index = sheet.getFirstRowNum() + 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null || text(row, 0).isEmpty()) {
                    continue;
                }
                cases.add(new TestCase(text(row, 0), text(row, 1), text(row, 2),
                        text(row, 3).equalsIgnoreCase("Y"), tags(text(row, 4))));
            }
            return List.copyOf(cases);
        }
    }

    private static java.util.Set<String> tags(String cell) {
        return Arrays.stream(cell.split(","))
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toSet());
    }

    private static Sheet sheet(Workbook book, String sheetName, Path workbook) {
        Sheet sheet = book.getSheet(sheetName);
        if (sheet == null) {
            List<String> names = IntStream.range(0, book.getNumberOfSheets())
                    .mapToObj(book::getSheetName).toList();
            throw new IllegalArgumentException(
                    "Sheet '" + sheetName + "' not found in " + workbook + ". Sheets: " + names);
        }
        return sheet;
    }

    static String text(Row row, int column) {
        Cell cell = row.getCell(column, MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
    }
}
