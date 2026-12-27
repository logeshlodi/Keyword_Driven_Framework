package io.github.logeshlodi.keyworddriven.utils;

import static io.github.logeshlodi.keyworddriven.constants.Constants.*;

import java.util.Locale;
import java.util.Optional;

import org.openqa.selenium.By;

/**
 * Turns the Locator column of the workbook into a Selenium {@link By}.
 *
 * <p>The small factory methods ({@code getId}, {@code getXpath}, ...) are kept from the first
 * version because they show the eight Selenium locator strategies one by one. {@link #parse}
 * is the single place that reads a cell such as {@code id=username}.
 */
public final class LocatorUtils {

    private LocatorUtils() {
    }

    /**
     * Parses {@code type=value}. Only the first {@code =} separates type and value, so XPath and
     * CSS values that contain {@code =} (for example {@code xpath=//input[@name='q']}) stay whole.
     *
     * @return empty when the cell is blank or {@code NA}
     * @throws IllegalArgumentException when the cell is not {@code type=value} or the type is unknown
     */
    public static Optional<By> parse(String cell) {
        if (cell == null || cell.isBlank() || cell.trim().equalsIgnoreCase(NOT_APPLICABLE)) {
            return Optional.empty();
        }
        String text = cell.trim();
        int separator = text.indexOf('=');
        if (separator <= 0 || separator == text.length() - 1) {
            throw new IllegalArgumentException(
                    "Locator must look like type=value, for example id=username, but was: " + text);
        }
        String type = text.substring(0, separator).trim();
        String value = text.substring(separator + 1).trim();

        return Optional.of(switch (type.toLowerCase(Locale.ROOT)) {
            case "id" -> getId(value);
            case "name" -> getName(value);
            case "xpath" -> getXpath(value);
            case "cssselector", "css" -> getCssSelector(value);
            case "classname", "class" -> getClassName(value);
            case "linktext", "link" -> getLinkText(value);
            case "partiallinktext" -> getPartialLinkText(value);
            case "tagname", "tag" -> getTagName(value);
            default -> throw new IllegalArgumentException("Unknown locator type '" + type + "' in '" + text
                    + "'. Use one of: " + String.join(", ", SUPPORTED_LOCATOR_TYPES));
        });
    }

    public static By getId(String locatorValue) {
        return By.id(locatorValue);
    }

    public static By getName(String locatorValue) {
        return By.name(locatorValue);
    }

    /**
     * {@code By.className} takes one class name without a dot. A value such as {@code .oxd-button}
     * or {@code btn primary} is CSS, so we say so instead of letting Selenium find nothing.
     */
    public static By getClassName(String locatorValue) {
        if (locatorValue.startsWith(".") || locatorValue.contains(" ")) {
            throw new IllegalArgumentException("className takes a single class name such as oxd-button, but was '"
                    + locatorValue + "'. For a CSS selector write css=" + locatorValue);
        }
        return By.className(locatorValue);
    }

    public static By getXpath(String locatorValue) {
        return By.xpath(locatorValue);
    }

    public static By getLinkText(String locatorValue) {
        return By.linkText(locatorValue);
    }

    public static By getPartialLinkText(String locatorValue) {
        return By.partialLinkText(locatorValue);
    }

    public static By getTagName(String locatorValue) {
        return By.tagName(locatorValue);
    }

    public static By getCssSelector(String locatorValue) {
        return By.cssSelector(locatorValue);
    }
}
