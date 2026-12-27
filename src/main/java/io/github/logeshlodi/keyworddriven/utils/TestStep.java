package io.github.logeshlodi.keyworddriven.utils;

import java.util.Optional;

import org.openqa.selenium.By;

import io.github.logeshlodi.keyworddriven.constants.Constants;

/**
 * One row of a steps sheet.
 *
 * <p>Why a record: the first version kept the current row in public static fields of
 * ExcelUtils, so every class read and wrote shared state and two tests could never run at
 * the same time. A record is an immutable value that is passed to the keyword that needs it.
 *
 * @param rowNumber the row number as Excel shows it (header is row 1)
 */
public record TestStep(int rowNumber, String testCaseId, String testCaseName, String description,
        String locator, String keyword, String data) {

    /** The parsed locator, or empty when the Locator column is blank or NA. */
    public Optional<By> by() {
        return LocatorUtils.parse(locator);
    }

    /** The parsed locator for keywords that act on an element. */
    public By requiredBy() {
        return by().orElseThrow(() -> new IllegalArgumentException(
                "Keyword '" + keyword + "' needs a locator in the Locator column, " + this));
    }

    /** True when the Test Data column holds a value other than NA. */
    public boolean hasData() {
        return !data.isBlank() && !data.equalsIgnoreCase(Constants.NOT_APPLICABLE);
    }

    /** The Test Data value for keywords that need one. */
    public String requiredData() {
        if (!hasData()) {
            throw new IllegalArgumentException(
                    "Keyword '" + keyword + "' needs a value in the Test Data column, " + this);
        }
        return data;
    }

    @Override
    public String toString() {
        return "row " + rowNumber + " (" + testCaseId + " " + description + ")";
    }
}
