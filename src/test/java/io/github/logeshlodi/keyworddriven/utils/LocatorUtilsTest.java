package io.github.logeshlodi.keyworddriven.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;

class LocatorUtilsTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            id=username                     | By.id: username
            name=password                   | By.name: password
            css=button[type='submit']       | By.cssSelector: button[type='submit']
            cssSelector=#login              | By.cssSelector: #login
            class=oxd-button                | By.className: oxd-button
            className=oxd-button            | By.className: oxd-button
            linkText=Directory              | By.linkText: Directory
            link=Directory                  | By.linkText: Directory
            partialLinkText=Direct          | By.partialLinkText: Direct
            tagName=h6                      | By.tagName: h6
            XPATH=//input[@name='q']        | By.xpath: //input[@name='q']
            """)
    void parsesEveryLocatorType(String cell, String expected) {
        assertThat(LocatorUtils.parse(cell)).map(By::toString).contains(expected);
    }

    @Test
    void keepsEqualsSignsInTheValue() {
        // The first version used split("=")[1], which cut this XPath to "//a[@href".
        assertThat(LocatorUtils.parse("xpath=//a[@href='/web/index.php?a=b']"))
                .contains(By.xpath("//a[@href='/web/index.php?a=b']"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"NA", "na", "   "})
    void blankOrNaMeansNoLocator(String cell) {
        assertThat(LocatorUtils.parse(cell)).isEmpty();
    }

    @Test
    void valuesThatContainNaAreStillLocators() {
        // The first version used contains("NA"), so id=NAME_FIELD was treated as "no locator".
        assertThat(LocatorUtils.parse("id=NAME_FIELD")).contains(By.id("NAME_FIELD"));
    }

    @Test
    void unknownTypeListsTheSupportedTypes() {
        assertThatThrownBy(() -> LocatorUtils.parse("label=User"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown locator type 'label'")
                .hasMessageContaining("cssSelector");
    }

    @ParameterizedTest
    @ValueSource(strings = {"username", "id=", "=username"})
    void rejectsCellsThatAreNotTypeEqualsValue(String cell) {
        assertThatThrownBy(() -> LocatorUtils.parse(cell)).hasMessageContaining("type=value");
    }

    @Test
    void classNameWithADotPointsToCss() {
        // The workbook had class=.oxd-button; By.className needs the name without the dot.
        assertThatThrownBy(() -> LocatorUtils.parse("class=.oxd-button"))
                .hasMessageContaining("css=.oxd-button");
    }
}
