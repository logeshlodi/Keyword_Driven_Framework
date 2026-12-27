package io.github.logeshlodi.keyworddriven.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.github.logeshlodi.keyworddriven.constants.Constants;

class ExcelUtilsTest {

    @TempDir
    Path tempDir;

    @Test
    void readsTheBundledWorkbook() throws IOException {
        List<TestStep> steps = ExcelUtils.readSteps(Constants.DEFAULT_WORKBOOK, Constants.PRACTICE_SHEET);

        assertThat(steps).isNotEmpty();
        assertThat(steps.getFirst().keyword()).isEqualTo("openBrowser");
        assertThat(steps.getFirst().rowNumber()).isEqualTo(2);
        assertThat(steps).allSatisfy(step -> assertThat(step.keyword()).isNotBlank());
    }

    @Test
    void readsTestCasesWithRunFlagAndTags() throws IOException {
        List<TestCase> cases = ExcelUtils.readTestCases(Constants.DEFAULT_WORKBOOK);

        TestCase first = cases.getFirst();
        assertThat(first.id()).isEqualTo("PRAC_01");
        assertThat(first.run()).isTrue();
        assertThat(first.tags()).contains("practice", "smoke");
        assertThat(cases).anySatisfy(testCase -> assertThat(testCase.run()).isFalse());
    }

    @Test
    void readsTheStepsOfOneTestCase() throws IOException {
        TestCase prac02 = new TestCase("PRAC_02", "", Constants.PRACTICE_SHEET, true, java.util.Set.of());

        List<TestStep> steps = ExcelUtils.readSteps(Constants.DEFAULT_WORKBOOK, prac02);

        assertThat(steps).isNotEmpty().allSatisfy(step -> assertThat(step.testCaseId()).isEqualTo("PRAC_02"));
        assertThat(steps.getLast().keyword()).isEqualTo("verifyText");
    }

    @Test
    void aTestCaseWithoutStepsIsAnError() {
        TestCase missing = new TestCase("NOPE_99", "", Constants.PRACTICE_SHEET, true, java.util.Set.of());

        assertThatThrownBy(() -> ExcelUtils.readSteps(Constants.DEFAULT_WORKBOOK, missing))
                .hasMessageContaining("No steps for NOPE_99");
    }

    @Test
    void numbersAreReadAsExcelShowsThem() throws IOException {
        Path workbook = workbook(sheet -> {
            Row row = sheet.createRow(1);
            row.createCell(Constants.TEST_CASE_ID_COLUMN).setCellValue("TC01");
            row.createCell(Constants.LOCATOR_COLUMN).setCellValue("id=age");
            row.createCell(Constants.KEYWORD_COLUMN).setCellValue("enterText");
            row.createCell(Constants.DATA_COLUMN).setCellValue(42); // numeric cell
        });

        TestStep step = ExcelUtils.readSteps(workbook, "Steps").getFirst();

        assertThat(step.data()).isEqualTo("42"); // cell.toString() gave "42.0"
    }

    @Test
    void skipsBlankRowsAndMissingCells() throws IOException {
        Path workbook = workbook(sheet -> {
            sheet.createRow(1).createCell(Constants.KEYWORD_COLUMN).setCellValue("openBrowser");
            sheet.createRow(2); // blank row
            sheet.createRow(4).createCell(Constants.KEYWORD_COLUMN).setCellValue("gotoURL");
        });

        List<TestStep> steps = ExcelUtils.readSteps(workbook, "Steps");

        assertThat(steps).extracting(TestStep::keyword).containsExactly("openBrowser", "gotoURL");
        assertThat(steps).extracting(TestStep::rowNumber).containsExactly(2, 5);
        assertThat(steps.getFirst().locator()).isEmpty();
    }

    @Test
    void missingSheetNamesTheSheetsThatExist() throws IOException {
        Path workbook = workbook(sheet -> { });

        assertThatThrownBy(() -> ExcelUtils.readSteps(workbook, "Nope"))
                .hasMessageContaining("Sheet 'Nope' not found")
                .hasMessageContaining("[Steps]");
    }

    private Path workbook(java.util.function.Consumer<Sheet> rows) throws IOException {
        Path file = tempDir.resolve("steps.xlsx");
        try (XSSFWorkbook book = new XSSFWorkbook(); OutputStream out = Files.newOutputStream(file)) {
            Sheet sheet = book.createSheet("Steps");
            sheet.createRow(0).createCell(0).setCellValue("Test Case ID");
            rows.accept(sheet);
            book.write(out);
        }
        return file;
    }
}
