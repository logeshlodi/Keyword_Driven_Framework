package io.github.logeshlodi.keyworddriven.actionkeywords;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.logeshlodi.keyworddriven.config.FrameworkConfig;
import io.github.logeshlodi.keyworddriven.driver.BrowserFactory;
import io.github.logeshlodi.keyworddriven.driver.BrowserType;
import io.github.logeshlodi.keyworddriven.utils.TestStep;

/**
 * The keyword library: each {@link Keyword} method is one action a sheet can ask for.
 *
 * <p>Changes from the first version, and why:
 * <ul>
 *   <li>Instance fields instead of {@code static WebDriver}: each test case gets its own
 *       ActionKeywords and its own browser, which is what makes parallel runs possible.</li>
 *   <li>Each keyword receives the {@link TestStep} it runs, instead of reading static fields.</li>
 *   <li>Explicit waits ({@link WebDriverWait}) replace a 300-second implicit wait set on every
 *       step. Selenium's documentation warns against mixing the two.</li>
 *   <li>{@link AutoCloseable}: the browser is always quit, even when a step fails.</li>
 * </ul>
 */
public class ActionKeywords implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(ActionKeywords.class);

    private final FrameworkConfig config;
    private WebDriver driver;
    private WebDriverWait wait;

    public ActionKeywords(FrameworkConfig config) {
        this.config = config;
    }

    /** Test Data: chrome, firefox or edge. {@code -Dkdf.browser} overrides it, for example in CI. */
    @Keyword
    public void openBrowser(TestStep step) {
        String browser = config.browserOverride().orElse(step.requiredData());
        LOG.info("Opening {} (headless={})", browser, config.headless());
        driver = BrowserFactory.create(BrowserType.from(browser), config.headless(), config.remoteUrl());
        wait = new WebDriverWait(driver, config.timeout());
    }

    /** Test Data: the URL to open. */
    @Keyword(aliases = "goToUrl")
    public void gotoURL(TestStep step) {
        driver().get(step.requiredData());
    }

    /** Types the Test Data into the element. */
    @Keyword(aliases = "typeText")
    public void enterText(TestStep step) {
        WebElement field = waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
        field.clear();
        field.sendKeys(step.requiredData());
    }

    /** Kept from the first sheet; same as enterText. */
    @Keyword
    public void enterUserName(TestStep step) {
        enterText(step);
    }

    /** Kept from the first sheet; same as enterText. The engine logs keywords, never Test Data, so the password stays out of the log. */
    @Keyword
    public void enterPassword(TestStep step) {
        enterText(step);
    }

    @Keyword
    public void click(TestStep step) {
        waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy())).click();
    }

    /**
     * Moves the mouse to a link, then clicks it. Uses the step's locator; the first version
     * always clicked the link "Directory" whatever the sheet said.
     */
    @Keyword
    public void clickLinks(TestStep step) {
        WebElement link = waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy()));
        new Actions(driver()).moveToElement(link).perform();
        link.click();
    }

    /** Picks the option whose visible text is the Test Data, in a native {@code <select>}. */
    @Keyword
    public void selectByVisibleText(TestStep step) {
        WebElement dropDown = waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
        new Select(dropDown).selectByVisibleText(step.requiredData());
    }

    /** Kept from the first sheet; same as selectByVisibleText. */
    @Keyword
    public void selectQALead(TestStep step) {
        selectByVisibleText(step);
    }

    /** Waits until the element is shown; for content that appears after a delay. */
    @Keyword
    public void waitForVisible(TestStep step) {
        waiter().until(ExpectedConditions.visibilityOfElementLocated(step.requiredBy()));
    }

    /** Checks that the element's text contains the Test Data, waiting for it to appear. */
    @Keyword(aliases = "assertText")
    public void verifyText(TestStep step) {
        By by = step.requiredBy();
        String expected = step.requiredData();
        try {
            waiter().until(ExpectedConditions.textToBePresentInElementLocated(by, expected));
        } catch (org.openqa.selenium.TimeoutException e) {
            String actual = driver().findElements(by).stream().findFirst().map(WebElement::getText).orElse("<no element>");
            throw new AssertionError("Expected text containing '" + expected + "' in " + by + " but was '" + actual + "'", e);
        }
    }

    /** Checks that the page title equals the Test Data. */
    @Keyword(aliases = "assertTitle")
    public void verifyTitle(TestStep step) {
        String expected = step.requiredData();
        try {
            waiter().until(ExpectedConditions.titleIs(expected));
        } catch (org.openqa.selenium.TimeoutException e) {
            throw new AssertionError("Expected title '" + expected + "' but was '" + driver().getTitle() + "'", e);
        }
    }

    /**
     * Picks an option in a dropdown built from divs (OrangeHRM 5, React or Angular widgets), where
     * Selenium's Select class cannot help: click the locator to open it, then click the element
     * with role="option" whose text is the Test Data.
     */
    @Keyword
    public void selectFromCustomDropdown(TestStep step) {
        waiter().until(ExpectedConditions.elementToBeClickable(step.requiredBy())).click();
        By option = By.xpath("//*[@role='option'][normalize-space()=" + xpathLiteral(step.requiredData()) + "]");
        waiter().until(ExpectedConditions.elementToBeClickable(option)).click();
    }

    /** Accepts a JavaScript alert; when Test Data is given, checks the alert's text first. */
    @Keyword
    public void acceptAlert(TestStep step) {
        Alert alert = waiter().until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        if (step.hasData() && !text.equals(step.data())) {
            throw new AssertionError("Expected alert '" + step.data() + "' but was '" + text + "'");
        }
    }

    /** Saves a screenshot named by the Test Data (or the test case ID) under the evidence folder. */
    @Keyword
    public void takeScreenshot(TestStep step) {
        String name = step.hasData() ? step.data() : step.testCaseId() + "-row" + step.rowNumber();
        saveEvidence(config.evidenceDir(), name);
    }

    /** Quits the browser. Optional: the engine also closes it at the end of a test case. */
    @Keyword(aliases = "closeURL")
    public void closeBrowser(TestStep step) {
        close();
    }

    /** The open browser; fails with a clear message when no openBrowser step ran first. */
    public WebDriver driver() {
        if (driver == null) {
            throw new IllegalStateException("No browser is open. Add an openBrowser step before this one.");
        }
        return driver;
    }

    private WebDriverWait waiter() {
        driver();
        return wait;
    }

    /**
     * Saves a screenshot and the page source when a browser is open. Called by the runner when a
     * case fails, so the failure can be understood without running it again.
     */
    public List<Path> saveEvidence(Path directory, String name) {
        if (driver == null) {
            return List.of();
        }
        String safeName = name.replaceAll("[^A-Za-z0-9._-]", "_");
        List<Path> saved = new ArrayList<>();
        try {
            Files.createDirectories(directory);
            if (driver instanceof TakesScreenshot camera) {
                Path png = directory.resolve(safeName + ".png");
                Files.copy(camera.getScreenshotAs(OutputType.FILE).toPath(), png, StandardCopyOption.REPLACE_EXISTING);
                saved.add(png);
            }
            Path html = directory.resolve(safeName + ".html");
            Files.writeString(html, Optional.ofNullable(driver.getPageSource()).orElse(""), StandardCharsets.UTF_8);
            saved.add(html);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save evidence to " + directory, e);
        } catch (WebDriverException e) {
            LOG.warn("Could not capture evidence: {}", e.getMessage());
        }
        return saved;
    }

    /** Writes a value as an XPath string literal, even when it contains quotes. */
    static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        return "concat('" + value.replace("'", "', \"'\", '") + "')";
    }

    @Override
    public void close() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
                wait = null;
            }
        }
    }
}
