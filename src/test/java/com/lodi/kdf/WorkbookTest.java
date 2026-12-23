package com.lodi.kdf;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;

import com.lodi.kdf.actionkeywords.ActionKeywords;
import com.lodi.kdf.actionkeywords.Keyword;
import com.lodi.kdf.constants.Constants;
import com.lodi.kdf.executionengine.KeywordRegistry;
import com.lodi.kdf.utilities.ExcelUtilities;
import com.lodi.kdf.utilities.TestCase;
import com.lodi.kdf.utilities.TestStep;

/**
 * Checks the workbook without a browser, so a typo in a sheet fails the build in seconds
 * instead of failing a browser run minutes later.
 */
class WorkbookTest {

    private final KeywordRegistry registry = KeywordRegistry.of(ActionKeywords.class);

    @Test
    void everyTestCasePointsToStepsThatExist() throws IOException {
        List<TestCase> cases = ExcelUtilities.readTestCases(Constants.DEFAULT_WORKBOOK);
        Set<String> ids = new HashSet<>();

        for (TestCase testCase : cases) {
            assertThat(ids.add(testCase.id())).as("duplicate id " + testCase.id()).isTrue();
            List<TestStep> steps = ExcelUtilities.readSteps(Constants.DEFAULT_WORKBOOK, testCase);
            assertThat(steps.getFirst().keyword()).as(testCase.id()).isEqualToIgnoringCase("openBrowser");
            for (TestStep step : steps) {
                assertThat(registry.find(step.keyword())).as(step.toString()).isPresent();
                step.by(); // throws when the locator cannot be parsed
            }
        }
    }

    @Test
    void everyStepRowBelongsToATestCase() throws IOException {
        Set<String> ids = new HashSet<>();
        ExcelUtilities.readTestCases(Constants.DEFAULT_WORKBOOK).forEach(testCase -> ids.add(testCase.id()));

        for (String sheet : List.of(Constants.PRACTICE_SHEET, Constants.LIVE_SHEET)) {
            for (TestStep step : ExcelUtilities.readSteps(Constants.DEFAULT_WORKBOOK, sheet)) {
                assertThat(ids).as(sheet + " " + step).contains(step.testCaseId());
            }
        }
    }

    @Test
    void keywordsSheetDocumentsExactlyTheKeywordMethods() throws IOException {
        Set<String> documented = new HashSet<>();
        try (InputStream in = Files.newInputStream(Constants.DEFAULT_WORKBOOK);
                Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = book.getSheet(Constants.KEYWORDS_SHEET);
            for (int row = 1; row <= sheet.getLastRowNum(); row++) {
                documented.add(sheet.getRow(row).getCell(0).getStringCellValue().toLowerCase(Locale.ROOT));
            }
        }
        Set<String> methods = new HashSet<>();
        for (var method : ActionKeywords.class.getMethods()) {
            if (method.isAnnotationPresent(Keyword.class)) {
                methods.add(method.getName().toLowerCase(Locale.ROOT));
            }
        }

        assertThat(documented).isEqualTo(methods);
    }

    @Test
    void legacySheetIsKeptForHistory() throws IOException {
        Set<String> keywords = new HashSet<>();
        try (InputStream in = Files.newInputStream(Constants.DEFAULT_WORKBOOK);
                Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = book.getSheet(Constants.LEGACY_SHEET);
            for (int row = 1; row <= sheet.getLastRowNum(); row++) {
                keywords.add(sheet.getRow(row).getCell(3).getStringCellValue());
            }
        }

        // Version 1 had one Java method per step; those keywords no longer exist on purpose.
        assertThat(keywords).contains("clickLogin", "clickDirectory", "clickSearch");
        assertThat(registry.find("clickLogin")).isEmpty();
    }
}
